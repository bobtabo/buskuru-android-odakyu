/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.activity;

/* $Id: TimeTableBusActivity.java 497 2015-03-28 18:45:33Z nagashiba $ */

import java.text.MessageFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.buskuru.odakyu.R;
import org.buskuru.odakyu.adapter.TimeTableBusListAdapter;
import org.buskuru.odakyu.parse.TimeTableBusListParser;
import org.buskuru.odakyu.util.CollectionUtil;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebSettings.ZoomDensity;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.TwoLineListItem;

/**
 * 時刻表バス選択画面を処理するアクティビティクラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 497 $ $Date: 2015-03-29 03:45:33 +0900 (日, 29 3 2015) $
 */
@SuppressWarnings("deprecation")
public class TimeTableBusActivity extends BaseActivity implements Runnable, OnItemClickListener {

	private ProgressDialog progressDialog;
	private TextView station;
	private ListView listView;

	private Handler handler = new Handler();

	private String selectStation;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.time_table_bus);

		findViewById(R.id.TextView01).setVisibility(View.INVISIBLE);
		findViewById(R.id.station).setVisibility(View.INVISIBLE);
		findViewById(R.id.TextView02).setVisibility(View.INVISIBLE);
		findViewById(R.id.LinearLayout).setVisibility(View.INVISIBLE);

		progressDialog = new ProgressDialog(TimeTableBusActivity.this);
		progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
		progressDialog.setMessage("読み込み中...");
		progressDialog.setCancelable(false);
		progressDialog.show();

		new Thread(this).start();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void run() {
		try {
			TimeUnit.SECONDS.sleep(1);
		} catch (InterruptedException e) {
		}

		handler.post(new Runnable() {
			@Override
			public void run() {
				selectStation = null;

				station = (TextView) findViewById(R.id.station);
				station.setText(getBusNaviApplication().getTimeTableDto().nameLinkMap.get("name"));

				listView = (ListView) TimeTableBusActivity.this.findViewById(R.id.ListView01);
				listView.setOnItemClickListener(TimeTableBusActivity.this);

				String url = MessageFormat.format(getString(R.string.odakyu_time_url),
						getBusNaviApplication().getTimeTableDto().nameLinkMap.get("link"));

				getWebView().loadUrl(url);
			}
		});
	}

	/**
	 * {@inheritDoc}
	 */
	@SuppressWarnings({ "unchecked" })
	@Override
	public void onItemClick(AdapterView<?> paramAdapterView, View paramView, int paramInt,
			long paramLong) {
		TwoLineListItem item = (TwoLineListItem) paramView;
		Map<String, String> param = (Map<String, String>) item.getTag();

		StringBuilder station = new StringBuilder();
		station.append(param.get("stationName")).append(" － ").append(item.getText1().getText())
				.append("\t").append(item.getText2().getText());
		selectStation = station.toString();

		Map<String, Object> params = new LinkedHashMap<String, Object>();
		params.put("station", selectStation);
		params.put("param", new String[] { param.get("stationId"), param.get("link") });
		((ParentActivityGroup) getParent()).showActivity(TimeTableActivity.class,
				Intent.FLAG_ACTIVITY_CLEAR_TOP, null, params);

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
	 * WebView設定を行います。
	 */
	@SuppressLint("SetJavaScriptEnabled")
	private WebView getWebView() {
		WebView webView = new WebView(this);
		webView.setVisibility(View.GONE);
		webView.addJavascriptInterface(this, "activity");
		webView.setWebViewClient(new WebViewClient() {
			public void onPageFinished(WebView view, String url) {
				view.loadUrl("javascript:window.activity.viewSource(document.documentElement.outerHTML);");
			}
		});

		WebSettings ws = webView.getSettings();
		ws.setBuiltInZoomControls(true);
		ws.setSupportZoom(true);
		ws.setJavaScriptEnabled(true);
		ws.setDefaultFontSize(18);
		ws.setDefaultZoom(ZoomDensity.FAR);

		webView.setInitialScale(25);

		return webView;
	}

	/**
	 * HTMLソースを解析し、Webページを表示します。
	 * 
	 * @param src
	 *            HTMLソース
	 */
	@JavascriptInterface
	public synchronized void viewSource(final String src) {
		handler.post(new Runnable() {
			@Override
			public void run() {
				String stationId = getBusNaviApplication().getTimeTableDto().nameLinkMap
						.get("link");
				String stationName = getBusNaviApplication().getTimeTableDto().nameLinkMap
						.get("name");
				TimeTableBusListParser parser = new TimeTableBusListParser(stationId, stationName);
				List<Map<String, String>> result = parser.parseList(src);
				if (CollectionUtil.isNotEmpty(result)) {
					TimeTableBusListAdapter adapter = new TimeTableBusListAdapter(
							getApplicationContext(), result, android.R.layout.simple_list_item_2,
							new String[] { "link", "name" }, new int[] { android.R.id.text1,
									android.R.id.text2 });

					listView.setAdapter(adapter);
					progressDialog.dismiss();

					findViewById(R.id.TextView01).setVisibility(View.VISIBLE);
					findViewById(R.id.station).setVisibility(View.VISIBLE);
					findViewById(R.id.TextView02).setVisibility(View.VISIBLE);
					findViewById(R.id.LinearLayout).setVisibility(View.VISIBLE);
				}
			}
		});
	}
}