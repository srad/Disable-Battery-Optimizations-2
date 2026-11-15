package in.jvapps.disable_battery_optimization.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import in.jvapps.disable_battery_optimization.R;
import in.jvapps.disable_battery_optimization.managers.KillerManager;
import in.jvapps.disable_battery_optimization.utils.KillerManagerUtils;
import in.jvapps.disable_battery_optimization.utils.LogUtils;

public class DialogKillerManagerBuilder {
    private Context mContext;

    public DialogKillerManagerBuilder() {
        contentResMessage = -1;
        titleResMessage = -1;
        iconRes = -1;
    }

    public DialogKillerManagerBuilder(Context context) {
        this();
        mContext = context;
    }

    private KillerManager.Actions mAction;

    private boolean enableDontShowAgain = true;

    private String titleMessage;
    private String contentMessage;

    private String positiveBtnStr;
    private String negativeBtnStr;

    private View.OnClickListener onPositive;
    private View.OnClickListener onNegative;

    @DrawableRes
    private int iconRes;

    @StringRes
    private int titleResMessage, contentResMessage;

    public DialogKillerManagerBuilder setContext(Context context) {
        mContext = context;
        return this;
    }

    public DialogKillerManagerBuilder setAction(KillerManager.Actions action) {
        mAction = action;
        return this;
    }

    public DialogKillerManagerBuilder setIconRes(@NonNull @DrawableRes int iconRes) {
        this.iconRes = iconRes;
        return this;
    }

    public DialogKillerManagerBuilder setDontShowAgain(boolean enable) {
        this.enableDontShowAgain = enable;
        return this;
    }

    public DialogKillerManagerBuilder setTitleMessage(@NonNull String titleMessage) {
        this.titleMessage = titleMessage;
        return this;
    }

    public DialogKillerManagerBuilder setContentMessage(@NonNull String contentMessage) {
        this.contentMessage = contentMessage;
        return this;
    }

    public DialogKillerManagerBuilder setTitleMessage(@StringRes @NonNull int titleResMessage) {
        this.titleResMessage = titleResMessage;
        return this;
    }

    public DialogKillerManagerBuilder setContentMessage(@StringRes @NonNull int contentResMessage) {
        this.contentResMessage = contentResMessage;
        return this;
    }

    public DialogKillerManagerBuilder setPositiveMessage(@NonNull String positiveMessage) {
        this.positiveBtnStr = positiveMessage;
        return this;
    }

    public DialogKillerManagerBuilder setNegativeMessage(@NonNull String negativeMessage) {
        this.negativeBtnStr = negativeMessage;
        return this;
    }

    public DialogKillerManagerBuilder setOnPositiveCallback(@NonNull View.OnClickListener onPositive) {
        this.onPositive = onPositive;
        return this;
    }

    public DialogKillerManagerBuilder setOnNegativeCallback(@NonNull View.OnClickListener onNegative) {
        this.onNegative = onNegative;
        return this;
    }

    public void show() {
        if (mContext == null) {
            throw new NullPointerException("Context can't be null");
        }
        if (mAction == null) {
            throw new NullPointerException("Action can't be null");
        }
        KillerManager.init(mContext);

        if (!KillerManager.isActionAvailable(mContext, mAction)) {
            LogUtils.i(this.getClass().getName(), "This action is not available for this device no need to show the dialog");
            return;
        }

        if (KillerManager.getDevice() == null) {
            LogUtils.i(this.getClass().getName(), "Device not in the list no need to show the dialog");
            return;
        }

        if (positiveBtnStr == null) {
            positiveBtnStr = mContext.getText(R.string.dialog_button).toString();
        }
        if (negativeBtnStr == null) {
            negativeBtnStr = mContext.getText(android.R.string.cancel).toString();
        }

        if (enableDontShowAgain && KillerManagerUtils.isDontShowAgain(mContext, mAction)) {
            return;
        }

        View customView = LayoutInflater.from(mContext).inflate(R.layout.md_dialog_custom_view, null);
        initView(customView);

        String title;
        if (titleResMessage != -1) {
            title = mContext.getString(titleResMessage);
        } else if (titleMessage != null && !titleMessage.isEmpty()) {
            title = titleMessage;
        } else {
            title = mContext.getString(R.string.dialog_title_notification,
                    KillerManager.getDevice().getDeviceManufacturer().toString());
        }

        int icon = (iconRes != -1) ? iconRes : android.R.drawable.ic_dialog_alert;

        // Framework AlertDialog: the AppCompat one crashes unless the host activity uses a
        // Theme.AppCompat descendant, which stock Flutter apps do not.
        AlertDialog.Builder builder = new AlertDialog.Builder(mContext, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(title)
                .setIcon(icon)
                .setView(customView)
                .setPositiveButton(positiveBtnStr, (dialog, which) -> {
                    KillerManager.doAction(mContext, mAction);
                    if (onPositive != null) {
                        onPositive.onClick(null);
                    }
                })
                .setNegativeButton(negativeBtnStr, (dialog, which) -> {
                    if (onNegative != null) {
                        onNegative.onClick(null);
                    }
                })
                // Back press / outside tap: treat as negative so callers' chains continue.
                .setOnCancelListener(dialog -> {
                    if (onNegative != null) {
                        onNegative.onClick(null);
                    }
                });

        builder.show();
    }

    private void initView(View view) {
        TextView contentTextView = view.findViewById(R.id.md_content);
        CheckBox doNotShowAgainCheckBox = view.findViewById(R.id.md_promptCheckbox);
        ImageView helpImageView = view.findViewById(R.id.md_imageView);

        if (contentResMessage != -1) {
            contentTextView.setText(contentResMessage);
        } else if (contentMessage != null && !contentMessage.isEmpty()) {
            contentTextView.setText(contentMessage);
        } else {
            contentTextView.setText(String.format(mContext.getString(R.string.dialog_huawei_notification),
                    mContext.getString(R.string.app_name)));
        }

        if (this.enableDontShowAgain) {
            doNotShowAgainCheckBox.setVisibility(View.VISIBLE);
            doNotShowAgainCheckBox.setText(R.string.dialog_do_not_show_again);
            doNotShowAgainCheckBox.setOnCheckedChangeListener((buttonView, isChecked) ->
                    KillerManagerUtils.setDontShowAgain(mContext, mAction, isChecked));
        }

        int helpImageRes = 0;
        switch (mAction) {
            case ACTION_AUTOSTART:
                helpImageRes = KillerManager.getDevice().getHelpImageAutoStart();
                break;
            case ACTION_POWERSAVING:
                helpImageRes = KillerManager.getDevice().getHelpImagePowerSaving();
                break;
            case ACTION_NOTIFICATIONS:
                helpImageRes = KillerManager.getDevice().getHelpImageNotification();
                break;
        }

        if (helpImageRes != 0) {
            helpImageView.setImageResource(helpImageRes);
        } else {
            helpImageView.setVisibility(View.GONE);
        }
    }
}