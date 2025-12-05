package com.clean.securitymaster.securitylock.model;

import com.clean.securitymaster.R;

/**
 * Created by lzx on 2017/1/8.
 */

public enum LockStage {
    Introduction(R.string.lock_tro_header, -1, true),

    HelpScreen(R.string.lock_to_record, -1, false),

    ChoiceTooShort(R.string.lock_too_short, -1, true),

    FirstChoiceValid(R.string.lock_tered_header, -1, false),

    NeedToConfirm(R.string.lock_needconfirm, -1, true),

    ConfirmWrong(R.string.lock_nlck_wrong, -1, true),

    ChoiceConfirmed(R.string.lock_ttern_nfird_header, -1, false);

    public final int headerMessage;
    public final int footerMessage;
    public final boolean patternEnabled;
    /**
     * @param headerMessage  The message displayed at the top.
     * @param footerMessage  The footer message.
     * @param patternEnabled Whether the pattern widget is enabled.
     */
    LockStage(int headerMessage, int footerMessage,
              boolean patternEnabled) {
        this.headerMessage = headerMessage;
        this.footerMessage = footerMessage;
        this.patternEnabled = patternEnabled;
    }
}
