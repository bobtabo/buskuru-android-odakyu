/*
 * BusKuru is a Busnavi program developed by BobTabo.
 *
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.adapter;

/* $Id: TimeTableFavoritesAdapter.java 497 2015-03-28 18:45:33Z nagashiba $ */

import java.util.List;
import java.util.Map;

import org.buskuru.odakyu.R;
import org.buskuru.odakyu.activity.TimeTableMainActivity;
import org.buskuru.odakyu.db.entity.TimeTableFavorites;
import org.buskuru.odakyu.db.logic.TimeTableFavoritesLogic;
import org.buskuru.odakyu.util.StringUtil;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

/**
 * 停留所リストのアダプタクラスです。
 *
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 497 $ $Date: 2015-03-29 03:45:33 +0900 (日, 29 3 2015) $
 */
public class TimeTableFavoritesAdapter extends SimpleAdapter implements OnClickListener {
	private List<? extends Map<String, ?>> _data;
	private LayoutInflater mInflater;
	private TimeTableFavoritesLogic timeTableFavoritesLogic;
	private TimeTableMainActivity activity;

	/**
	 * コンストラクタ。
	 *
	 * @param context
	 * @param data
	 * @param resource
	 * @param from
	 * @param to
	 */
	public TimeTableFavoritesAdapter(Context context, List<? extends Map<String, ?>> data,
			int resource, String[] from, int[] to) {
		super(context, data, resource, from, to);

		_data = data;

		activity = (TimeTableMainActivity) context;
		mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		timeTableFavoritesLogic = new TimeTableFavoritesLogic(context);
	}

	/**
	 * {@inheritDoc}
	 */
	@SuppressLint({ "ViewHolder", "InflateParams" })
	@SuppressWarnings({ "unchecked" })
	@Override
	public View getView(final int position, View convertView, ViewGroup parent) {
		convertView = mInflater.inflate(R.layout.favorires_time_table_row, null);
		Map<String, Object> map = (Map<String, Object>) ((ListView) parent)
				.getItemAtPosition(position);

		TextView textView1 = (TextView) convertView.findViewById(R.id.textView1);
		TextView textView2 = (TextView) convertView.findViewById(R.id.textView2);

		StringBuilder name = new StringBuilder();
		if (StringUtil.isNotEmpty((String) map.get("from_name"))) {
			name.append((String) map.get("from_name")).append(" －");
		}
		name.append((String) map.get("name"));

		map.put("favorires", name.toString());
		map.put("position", position);
		map.put("parent", parent);

		textView1.setText(name.toString());
		textView1.setTextSize(13);
		textView1.setTag(map.get("id"));

		textView2.setText((String) map.get("sub_name"));
		textView2.setTextSize(10);

		Button remove = (Button) convertView.findViewById(R.id.remove);
		remove.setOnClickListener(this);
		remove.setTextSize(12f);
		remove.setTag(map);

		return convertView;
	}

	/**
	 * {@inheritDoc}
	 */
	@SuppressWarnings({ "unchecked", "unlikely-arg-type" })
	public void onClick(View v) {
		Map<String, Object> map = (Map<String, Object>) ((Button) v).getTag();
		TimeTableFavorites entity = new TimeTableFavorites();
		entity.setId((Integer) map.get("id"));
		entity.setName((String) map.get("name"));
		timeTableFavoritesLogic.deleteByName(entity);
		getData().remove((String) map.get("favorires"));
		notifyDataSetChanged();
		activity.onResume();
	}

	/**
	 * リストデータを取得します。
	 *
	 * @return リストデータ
	 */
	public List<? extends Map<String, ?>> getData() {
		return _data;
	}
}
