/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.activity;

/* $Id: TimeTableStationListActivity.java 486 2015-02-08 10:29:36Z nagashiba $ */

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.MessageFormat;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.buskuru.odakyu.BusNaviApplication;
import org.buskuru.odakyu.R;
import org.buskuru.odakyu.adapter.StationListAdapter;
import org.buskuru.odakyu.db.entity.TimeTableStationHistory;
import org.buskuru.odakyu.db.logic.TimeTableStationHistoryLogic;
import org.buskuru.odakyu.exceptions.StationNotFoundException;
import org.buskuru.odakyu.parse.TimeTableStationIdParser;
import org.buskuru.odakyu.util.HttpUtil;
import org.buskuru.odakyu.util.MapUtil;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ListView;

/**
 * 時刻表／停留所選択を処理するアクティビティクラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 486 $ $Date: 2015-02-08 19:29:36 +0900 (日, 08 2 2015) $
 */
public class TimeTableStationListActivity extends BaseActivity implements OnItemClickListener {
	private ListView listView;
	private TimeTableStationHistoryLogic timeTableStationHistoryLogic;
	private ProgressDialog progressDialog;
	private Handler handler = new Handler();

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.station_list);

		timeTableStationHistoryLogic = new TimeTableStationHistoryLogic(this);

		listView = (ListView) this.findViewById(R.id.ListView01);
		listView.setOnItemClickListener(this);

		StationListAdapter adapter = new StationListAdapter(this, getBusNaviApplication()
				.getStationFromToDto().getStation().stationMapList,
				android.R.layout.simple_list_item_1, new String[] { "link", "name" },
				new int[] { android.R.id.text1 });

		listView.setAdapter(adapter);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	protected void onResume() {
		super.onResume();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onItemClick(AdapterView<?> paramAdapterView, View paramView, int paramInt,
			long paramLong) {

		progressDialog = new ProgressDialog(TimeTableStationListActivity.this);
		progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
		progressDialog.setMessage("読み込み中...");
		progressDialog.setCancelable(false);
		progressDialog.show();

		final int index = paramInt;

		handler.post(new Runnable() {
			public void run() {
				try {
					TimeUnit.SECONDS.sleep(1);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}

				Map<String, String> stationMap = (Map<String, String>) getBusNaviApplication()
						.getStationFromToDto().getStation().stationMapList.get(index);

				String url = getString(R.string.odakyu_time_station_id_search);
				try {
					url = MessageFormat.format(url,
							URLEncoder.encode(stationMap.get("name"), "Shift_JIS"),
							URLEncoder.encode(stationMap.get("name"), "Shift_JIS"));

					HtmlTask htmlTask = new HtmlTask(url);
					htmlTask.execute();
					String src = htmlTask.get();

					TimeTableStationIdParser parser = new TimeTableStationIdParser(stationMap
							.get("name"));
					Map<String, String> result = parser.parse(src);

					if (MapUtil.isEmpty(result)) {
						throw new StationNotFoundException("バス停リストが見つかりません。");
					}

					getBusNaviApplication().getStationFromToDto().getStation().resultMap = result;

					TimeTableStationHistory parameter = new TimeTableStationHistory();
					parameter.setBusId(((BusNaviApplication) getApplication()).getBusId());
					parameter.setStationId(Integer.valueOf(result.get("link")));
					parameter.setName(result.get("name"));
					parameter.setUrl(result.get("link"));
					timeTableStationHistoryLogic.insertOrUpdate(parameter);

					((ParentActivityGroup) getParent()).showActivity(TimeTableMainActivity.class,
							Intent.FLAG_ACTIVITY_CLEAR_TOP);

				} catch (UnsupportedEncodingException e) {
					e.printStackTrace();
				} catch (InterruptedException e) {
					e.printStackTrace();
				} catch (ExecutionException e) {
					e.printStackTrace();
				} finally {
					if (progressDialog != null) {
						progressDialog.dismiss();
						progressDialog = null;
					}
				}
			}
		});
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean onKeyDown(int keyCode, KeyEvent event) {
		if (keyCode == KeyEvent.KEYCODE_BACK) {
			((ParentActivityGroup) getParent()).showActivity(TimeTableMainActivity.class,
					Intent.FLAG_ACTIVITY_CLEAR_TOP);
		}
		return true;
	}

	/**
	 * バス停HTML取得タスククラスです。
	 */
	private class HtmlTask extends AsyncTask<Void, Void, String> {
		private String _url;

		public HtmlTask(String url) {
			_url = url;
		}

		@Override
		protected String doInBackground(Void... paramArrayOfParams) {
			String html = HttpUtil.getHtmlEx(_url);
			return html;
		}
	}
}
