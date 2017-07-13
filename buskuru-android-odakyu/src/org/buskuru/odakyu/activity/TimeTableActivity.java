/*
 * BusKuru is a Busnavi program developed by BobTabo.
 *
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.activity;

/* $Id: TimeTableActivity.java 481 2015-02-07 11:33:07Z nagashiba $ */

import java.text.MessageFormat;
import java.util.concurrent.TimeUnit;

import org.buskuru.odakyu.R;
import org.buskuru.odakyu.annotation.UseMenu;
import org.buskuru.odakyu.db.entity.TimeTableFavorites;
import org.buskuru.odakyu.db.logic.TimeTableFavoritesLogic;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebSettings.ZoomDensity;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * 時刻表画面を処理するアクティビティクラスです。
 *
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 481 $ $Date: 2015-02-07 20:33:07 +0900 (土, 07 2 2015) $
 */
@SuppressWarnings("deprecation")
@UseMenu
public class TimeTableActivity extends BaseActivity implements Runnable {
	private ProgressDialog progressDialog;
	private WebView webView;
	private Handler handler = new Handler();

	private TimeTableFavoritesLogic timeTableFavoritesLogic;

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.time_table);

		timeTableFavoritesLogic = new TimeTableFavoritesLogic(this);

		progressDialog = new ProgressDialog(TimeTableActivity.this);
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

				String url = getTimeBusUrl();

				webView = (WebView) findViewById(R.id.webview);
				webViewSetting();
				webView.loadUrl(url);
			}
		});
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		TimeTableFavorites entity = new TimeTableFavorites();
		entity.setName(getIntent().getStringExtra("station"));
		entity.setUrl(getTimeBusUrl());
		entity.setNextTime("0");
		timeTableFavoritesLogic.insertOrUpdate(entity);
		return true;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public boolean onPrepareOptionsMenu(Menu menu) {
		for (int i = 0; i < menu.size(); i++) {
			MenuItem menuItem = menu.getItem(i);
			menuItem.setVisible((menuItem.getItemId() == R.id.favorites));
		}
		return true;
	}

	/**
	 * WebView設定を行います。
	 */
	@SuppressLint("SetJavaScriptEnabled")
	private void webViewSetting() {
		webView.setWebViewClient(new WebViewClient() {
			public void onPageFinished(WebView view, String url) {
				if (progressDialog != null) {
					progressDialog.dismiss();
					progressDialog = null;
				}
			}
		});

		webView.setWebChromeClient(new WebChromeClient() {
			public void onProgressChanged(WebView view, int progress) {
				setProgress(progress * 1000);
			}
		});

		WebSettings ws = webView.getSettings();
		ws.setBuiltInZoomControls(true);
		ws.setSupportZoom(true);
		ws.setJavaScriptEnabled(true);
		ws.setDefaultZoom(ZoomDensity.FAR);
//		ws.setPluginsEnabled(true);
		ws.setLoadWithOverviewMode(true);
		ws.setUseWideViewPort(true);

		webView.setInitialScale(1);
	}

	/**
	 * 時刻表URLを取得します。
	 *
	 * @return 時刻表URL
	 */
	private String getTimeBusUrl() {
		String url = null;
		boolean favorites = getIntent().getBooleanExtra("favorites", false);

		if (favorites) {
			url = getIntent().getStringExtra("param");
		} else {
			Object[] param = getIntent().getStringArrayExtra("param");
			url = MessageFormat.format(getString(R.string.odakyu_time_bus_url), param);
		}

		return url;
	}
}
