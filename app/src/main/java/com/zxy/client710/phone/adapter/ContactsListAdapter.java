package com.zxy.client710.phone.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.zxy.client710.R;
import com.zxy.client710.phone.bean.Contacts;
import com.zxy.client710.phone.view.WrapHeightGridView;
import com.zxy.client710.utils.Logger;
import com.zxy.client710.utils.PinyinComaparator;
import com.zxy.client710.utils.PinyinConverter;
import com.zxy.client710.utils.PinyinUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;


/**
 * Created by 吴海辉 on 2017/1/16.
 */
public class ContactsListAdapter extends BaseAdapter {
    private static final int VIEW_TYPE_COUNT = 3;

    private Context mContext;
    private LayoutInflater inflater;
    private List<Contacts> mCities;
    private HashMap<String, Integer> letterIndexes;
    private String[] sections;
    private OnCityClickListener onCityClickListener;
    private Contacts locatedCity;

    public ContactsListAdapter(Context mContext, List<Contacts> mCities) {
        this.mContext = mContext;
        this.mCities = mCities;
        this.inflater = LayoutInflater.from(mContext);
        if (mCities == null){
            mCities = new ArrayList<>();
        }
        Collections.sort(mCities,new PinyinComaparator(Locale.CHINA));
        mCities.add(0, new Contacts("最近", "13632744660","aa"));
        mCities.add(1, new Contacts("常用", "13632744661","bb"));
        int size = mCities.size();
        letterIndexes = new HashMap<>();
        sections = new String[size];
        for (int index = 2; index < size; index++){
            //当前城市拼音首字母
            String currentLetter = PinyinUtils.getFirstLetter(PinyinConverter.toPinyin(mCities.get(index).getName()));
            //上个首字母，如果不存在设为""
            String previousLetter = index >= 1 ? PinyinUtils.getFirstLetter(PinyinConverter.toPinyin(mCities.get(index - 1).getName())) : "";
            //前面一个字母是否等于后面一个，是的话不添加，否的话添加，并记录下位置
            if (!TextUtils.equals(currentLetter, previousLetter)){
                letterIndexes.put(currentLetter, index);
                sections[index] = currentLetter;
            }
        }
    }

    /**
     * 更新定位状态
     */
    public void updateLocateState(Contacts city){
        this.locatedCity = city;
        notifyDataSetChanged();
    }


    /**
     * 获取字母索引的位置,得到对应list的位子
     * @param letter
     * @return
     */
    public int getLetterPosition(String letter){
        Integer integer = letterIndexes.get(letter);
        return integer == null ? -1 : integer;
    }
        //三种类型
    @Override
    public int getViewTypeCount() {
        return VIEW_TYPE_COUNT;
    }
//类型返回
    @Override
    public int getItemViewType(int position) {
        return position < VIEW_TYPE_COUNT - 1 ? position : VIEW_TYPE_COUNT - 1;
    }

    @Override
    public int getCount() {
        return mCities == null ? 0: mCities.size();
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
    public View getView(final int position, View view, ViewGroup parent) {
        CityViewHolder holder;
        int viewType = getItemViewType(position);

        switch (viewType){
            case 0:     //最近
                view = inflater.inflate(R.layout.cityselect_view_locate_city, parent, false);
                ViewGroup container = (ViewGroup) view.findViewById(R.id.layout_locate);
                TextView state = (TextView) view.findViewById(R.id.tv_located_city);
                if(locatedCity!=null) {
                    state.setText(locatedCity.getName());
                }
                view.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        onCityClickListener.onCityClick(locatedCity);
                    }
                });
                break;
            case 1:     //常用
                view = inflater.inflate(R.layout.cityselect_view_hot_city, parent, false);
                WrapHeightGridView gridView = (WrapHeightGridView) view.findViewById(R.id.gridview_hot_city);
                List<Contacts> hot = new ArrayList<Contacts>();
                if(mCities.size()>5) {
                    hot.add(mCities.get(3));
                    hot.add(mCities.get(4));
                    hot.add(mCities.get(5));
                }
                final HotCityGridAdapter hotCityGridAdapter = new HotCityGridAdapter(mContext,hot);
                gridView.setAdapter(hotCityGridAdapter);
                gridView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        if (onCityClickListener != null){
                            onCityClickListener.onCityClick(hotCityGridAdapter.getItem(position));
                        }
                    }
                });

                break;
            case 2:     //所有
                if (view == null){
                    view = inflater.inflate(R.layout.cityselect_item_city_listview, parent, false);
                    holder = new CityViewHolder();
                    holder.letter = (TextView) view.findViewById(R.id.tv_item_city_listview_letter);
                    holder.name = (TextView) view.findViewById(R.id.tv_item_city_listview_name);
                    view.setTag(holder);
                }else{
                    holder = (CityViewHolder) view.getTag();
                }
                if (position >= 1){
                    final String city = mCities.get(position).getName();
                    final String num = mCities.get(position).getPhone();
                    final  Long id = mCities.get(position).getId();
                    holder.name.setText(city);
                    String currentLetter = PinyinUtils.getFirstLetter(PinyinConverter.toPinyin(mCities.get(position).getName()));
                    String previousLetter = position >= 1 ? PinyinUtils.getFirstLetter(PinyinConverter.toPinyin(mCities.get(position).getName())) : "";
                    if (!TextUtils.equals(currentLetter, previousLetter)){
                        holder.letter.setVisibility(View.VISIBLE);
                        holder.letter.setText(currentLetter);
                    }else{
                        holder.letter.setVisibility(View.GONE);
                    }
                    holder.name.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (onCityClickListener != null){
                                onCityClickListener.onCityClick(mCities.get(position));
                            }
                        }
                    });
                    holder.name.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View view) {
                            if (onCityClickListener != null){
                                onCityClickListener.onLocateClick(view,mCities.get(position));
                            }
                            return true;
                        }
                    });
                }

                break;
        }
        return view;
    }
//城市的viewHolder
    public static class CityViewHolder{
        TextView letter;
        TextView name;
    }

    public void setOnCityClickListener(OnCityClickListener listener){
        this.onCityClickListener = listener;
    }

    public interface OnCityClickListener{
        void onCityClick(Contacts contacts);
        void onLocateClick(View view,Contacts contacts);
    }
}
