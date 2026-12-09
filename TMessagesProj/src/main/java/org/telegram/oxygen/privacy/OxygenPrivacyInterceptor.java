package org.telegram.oxygen.privacy;

import org.telegram.oxygen.core.OxygenConfig;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

public final class OxygenPrivacyInterceptor {

    private OxygenPrivacyInterceptor() {}

    public static boolean interceptRequest(TLObject object, RequestDelegate onComplete) {
        if (OxygenConfig.suppressReadReceipts) {
            if (object instanceof TLRPC.TL_messages_readHistory
                    || object instanceof TLRPC.TL_channels_readHistory
                    || object instanceof TLRPC.TL_messages_readMessageContents) {
                if (onComplete != null) {
                    TLRPC.TL_messages_affectedMessages fakeAck = new TLRPC.TL_messages_affectedMessages();
                    fakeAck.pts = -1;
                    fakeAck.pts_count = 0;
                    onComplete.run(fakeAck, null);
                }
                return true;
            }
        }

        if (OxygenConfig.suppressTypingStatus) {
            if (object instanceof TLRPC.TL_messages_setTyping) {
                if (onComplete != null) {
                    onComplete.run(new TLRPC.TL_boolTrue(), null);
                }
                return true;
            }
        }

        return false;
    }
}
