/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.util;

/* $Id: NetworkUtil.java 469 2015-02-04 16:36:32Z nagashiba $ */

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

/**
 * ネットワーク関連の共通処理を行います。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 469 $ $Date: 2015-02-05 01:36:32 +0900 (木, 05 2 2015) $
 */
public final class NetworkUtil {

	/**
	 * ネットワークに接続されているか確認します。
	 * 
	 * @param context
	 *            コンテキスト
	 * @return 接続されている場合 true を返します
	 */
	public static boolean isConnected(Context context) {
		ConnectivityManager cm = (ConnectivityManager) context
				.getSystemService(Context.CONNECTIVITY_SERVICE);
		NetworkInfo networkInfo = cm.getActiveNetworkInfo();
		if (networkInfo != null) {
			return cm.getActiveNetworkInfo().isConnected();
		}
		return false;
	}
}
