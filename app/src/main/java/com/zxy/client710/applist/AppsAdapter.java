package com.zxy.client710.applist;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;


import com.zxy.client710.R;

import java.util.List;

public class AppsAdapter extends RecyclerView.Adapter<AppsAdapter.ViewHolder> {
    private static final String TAG = "AppsAdapter";
    private Context context;
    private PackageManager packageManager;
    private List<LauncherActivityInfo> launcherActivityInfoList;
    private boolean isdelay = false;
    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.iv_app_item);
            textView = itemView.findViewById(R.id.tv_app_item);
            itemView.setOnClickListener(listener);
            itemView.setOnLongClickListener(longClickListener);
        }

        public View.OnClickListener listener = new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onClick(View v) {
                ComponentName componentName = launcherActivityInfoList.get(getAdapterPosition()).getComponentName();
                Intent i = new Intent();
                i.setComponent(componentName);
                context.startActivity(i);
            }
        };

        public View.OnLongClickListener longClickListener = new View.OnLongClickListener() {

            @Override
            public boolean onLongClick(View v) {
                ApplicationInfo applicationInfo = launcherActivityInfoList.get(getAdapterPosition()).getApplicationInfo();
                if ((applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) <= 0) {
                    Log.i(TAG, "onLongClick: 1");
                    //第三方应用
//                    CustomOperateDialog customOperateDialog = new CustomOperateDialog(context, applicationInfo.packageName);
//                    customOperateDialog.setClickedView(v);
//                    customOperateDialog.show();
                    Uri uri = Uri.fromParts("package", applicationInfo.packageName, null);
                    //  Intent intent =new Intent(Intent.ACTION_DELETE, uri);
                    Intent intent = new Intent();
                    intent.setComponent(new ComponentName("com.android.packageinstaller", "com.android.packageinstaller.UninstallerActivity"));
                    intent.setData(uri);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.getApplicationContext().startActivity(intent);
                    Log.i(TAG, "onLongClick: 1" + applicationInfo.packageName);
                } else {
                    Log.i(TAG, "onLongClick: 2");
                    //系统应用
                    Toast.makeText(context, "system applications", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        };

    }
    public AppsAdapter(Context context, List<LauncherActivityInfo> launcherActivityInfoList){
        this.context = context;
        this.launcherActivityInfoList = launcherActivityInfoList;
        packageManager = context.getPackageManager();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.v(TAG, "Create");
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.app_layout, parent, false);

        ViewHolder holder = new ViewHolder(view);
        return holder;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Log.v(TAG, "Bind");
        LauncherActivityInfo launcherActivityInfo = this.launcherActivityInfoList.get(position);
        holder.imageView.setImageDrawable(launcherActivityInfo.getIcon(0));
        holder.textView.setText(launcherActivityInfo.getApplicationInfo().loadLabel(packageManager).toString());
    }

    @Override
    public int getItemCount() {
        return launcherActivityInfoList.size();
    }

    public void update(List<LauncherActivityInfo> launcherActivityInfoList)
    {
        this.launcherActivityInfoList = launcherActivityInfoList;
    }

}
