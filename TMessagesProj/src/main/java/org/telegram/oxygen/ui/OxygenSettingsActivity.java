package org.telegram.oxygen.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import org.telegram.messenger.R;
import org.telegram.oxygen.core.OxygenConfig;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RecyclerListView;

public class OxygenSettingsActivity extends BaseFragment {

    private static final int ROW_HEADER_APPEARANCE = 0;
    private static final int ROW_AMOLED_BLACK = 1;
    private static final int ROW_DYNAMIC_COLOR = 2;
    private static final int ROW_AVATAR_SHAPE = 3;
    private static final int ROW_HEADER_PRIVACY = 4;
    private static final int ROW_NO_READ_RECEIPTS = 5;
    private static final int ROW_NO_TYPING_STATUS = 6;
    private static final int ROW_CONFIRM_FORWARD = 7;
    private static final int ROW_HEADER_PERFORMANCE = 8;
    private static final int ROW_LOW_RAM_MODE = 9;
    private static final int ROW_COUNT = 10;

    private RecyclerListView listView;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle("OxygenGram Settings");
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        listView = new RecyclerListView(context);
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        listView.setAdapter(new ListAdapter(context));
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        listView.setOnItemClickListener((view, position) -> {
            if (position == ROW_AMOLED_BLACK) {
                boolean next = !OxygenConfig.amoledBlackEnabled;
                OxygenConfig.setBoolean("amoled_black", next);
                ((TextCheckCell) view).setChecked(next);
            } else if (position == ROW_DYNAMIC_COLOR) {
                boolean next = !OxygenConfig.dynamicColorEnabled;
                OxygenConfig.setBoolean("dynamic_color", next);
                ((TextCheckCell) view).setChecked(next);
            } else if (position == ROW_AVATAR_SHAPE) {
                int nextRadius = OxygenConfig.avatarCornerRadiusPercent == 50 ? 24
                        : (OxygenConfig.avatarCornerRadiusPercent == 24 ? 12 : 50);
                OxygenConfig.setInt("avatar_radius", nextRadius);
                if (listView.getAdapter() != null) {
                    listView.getAdapter().notifyItemChanged(ROW_AVATAR_SHAPE);
                }
            } else if (position == ROW_NO_READ_RECEIPTS) {
                boolean next = !OxygenConfig.suppressReadReceipts;
                OxygenConfig.setBoolean("privacy_no_read", next);
                ((TextCheckCell) view).setChecked(next);
            } else if (position == ROW_NO_TYPING_STATUS) {
                boolean next = !OxygenConfig.suppressTypingStatus;
                OxygenConfig.setBoolean("privacy_no_typing", next);
                ((TextCheckCell) view).setChecked(next);
            } else if (position == ROW_CONFIRM_FORWARD) {
                boolean next = !OxygenConfig.confirmBeforeForward;
                OxygenConfig.setBoolean("privacy_confirm_forward", next);
                ((TextCheckCell) view).setChecked(next);
            } else if (position == ROW_LOW_RAM_MODE) {
                boolean next = !OxygenConfig.reduceAnimationsOnLowRam;
                OxygenConfig.setBoolean("perf_low_ram_mode", next);
                ((TextCheckCell) view).setChecked(next);
            }
        });

        fragmentView = frameLayout;
        return fragmentView;
    }

    private static class ListAdapter extends RecyclerListView.SelectionAdapter {
        private final Context context;

        ListAdapter(Context context) {
            this.context = context;
        }

        @Override
        public int getItemCount() {
            return ROW_COUNT;
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int type = holder.getItemViewType();
            return type == 1 || type == 2;
        }

        @Override
        public int getItemViewType(int position) {
            if (position == ROW_HEADER_APPEARANCE || position == ROW_HEADER_PRIVACY || position == ROW_HEADER_PERFORMANCE) {
                return 0;
            }
            if (position == ROW_AVATAR_SHAPE) {
                return 2;
            }
            return 1;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            if (viewType == 0) {
                view = new HeaderCell(context);
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            } else if (viewType == 2) {
                view = new TextSettingsCell(context);
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            } else {
                view = new TextCheckCell(context);
                view.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            int type = holder.getItemViewType();
            if (type == 0) {
                HeaderCell cell = (HeaderCell) holder.itemView;
                if (position == ROW_HEADER_APPEARANCE) cell.setText("Appearance");
                else if (position == ROW_HEADER_PRIVACY) cell.setText("OxygenGram Privacy");
                else if (position == ROW_HEADER_PERFORMANCE) cell.setText("Performance");
            } else if (type == 2) {
                TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                String shapeLabel = OxygenConfig.avatarCornerRadiusPercent == 50 ? "Circle (50%)"
                        : (OxygenConfig.avatarCornerRadiusPercent == 24 ? "Squircle (24%)" : "Rounded Square (12%)");
                cell.setTextAndValue("Avatar Shape", shapeLabel, false);
            } else {
                TextCheckCell cell = (TextCheckCell) holder.itemView;
                if (position == ROW_AMOLED_BLACK) {
                    cell.setTextAndCheck("AMOLED Black Theme", OxygenConfig.amoledBlackEnabled, true);
                } else if (position == ROW_DYNAMIC_COLOR) {
                    cell.setTextAndCheck("Material You Dynamic Color", OxygenConfig.dynamicColorEnabled, true);
                } else if (position == ROW_NO_READ_RECEIPTS) {
                    cell.setTextAndCheck("Don't Send Read Receipts", OxygenConfig.suppressReadReceipts, true);
                } else if (position == ROW_NO_TYPING_STATUS) {
                    cell.setTextAndCheck("Hide Typing Status", OxygenConfig.suppressTypingStatus, true);
                } else if (position == ROW_CONFIRM_FORWARD) {
                    cell.setTextAndCheck("Confirm Before Forwarding", OxygenConfig.confirmBeforeForward, false);
                } else if (position == ROW_LOW_RAM_MODE) {
                    cell.setTextAndCheck("Low-RAM & Battery Saver Mode", OxygenConfig.reduceAnimationsOnLowRam, false);
                }
            }
        }
    }
}
