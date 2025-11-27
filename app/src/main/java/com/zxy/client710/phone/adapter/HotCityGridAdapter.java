package com.zxy.client710.phone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.zxy.client710.R;
import com.zxy.client710.phone.bean.Contacts;

import java.util.ArrayList;
import java.util.List;



/**
 * Created by 吴海辉 on 2017/1/16.
 */
public class HotCityGridAdapter extends BaseAdapter {
    private Context mContext;
    private List<Contacts> mCities;

    public HotCityGridAdapter(Context context, List<Contacts> mCities) {
        this.mContext = context;
       this.mCities=mCities;

    }

    @Override
    public int getCount() {
        return mCities == null ? 0 : mCities.size();
    }

    @Override
    public Contacts getItem(int position) {
        return mCities == null ? null : mCities.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        HotCityViewHolder holder;
        if (view == null){
            view = LayoutInflater.from(mContext).inflate(R.layout.cityselect_item_hot_city_gridview, parent, false);
            holder = new HotCityViewHolder();
            holder.name = (TextView) view.findViewById(R.id.tv_hot_city_name);
            view.setTag(holder);
        }else{
            holder = (HotCityViewHolder) view.getTag();
        }
        holder.name.setText(mCities.get(position).getName());
        return view;
    }

    public static class HotCityViewHolder{
        TextView name;
    }
}
