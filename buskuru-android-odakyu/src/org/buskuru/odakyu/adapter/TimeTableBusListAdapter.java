/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.adapter;

/* $Id: TimeTableBusListAdapter.java 480 2015-02-07 09:47:21Z nagashiba $ */

import java.util.List;
import java.util.Map;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TwoLineListItem;

/**
 * 停留所リストのアダプタクラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 480 $ $Date: 2015-02-07 18:47:21 +0900 (土, 07 2 2015) $
 */
@SuppressWarnings("deprecation")
public class TimeTableBusListAdapter extends SimpleAdapter {

	/**
	 * コンストラクタ。
	 * 
	 * @param context
	 *            context
	 * @param data
	 *            data
	 * @param resource
	 *            resource
	 * @param from
	 *            from
	 * @param to
	 *            to
	 */
	public TimeTableBusListAdapter(Context context, List<Map<String, String>> data, int resource,
			String[] from, int[] to) {
		super(context, data, resource, from, to);
	}

	/**
	 * {@inheritDoc}
	 */
	@SuppressWarnings({ "unchecked" })
	@Override
	public View getView(int position, View convertView, ViewGroup parent) {
		Map<String, String> map = (Map<String, String>) ((ListView) parent)
				.getItemAtPosition(position);

		TwoLineListItem result = (TwoLineListItem) super.getView(position, convertView, parent);
		result.getText1().setText(map.get("name"));
		result.getText1().setTextSize(15);
		result.getText2().setText(map.get("message"));

		result.setTag(map);

		return result;
	}
}
