/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.util;

/* $Id: CollectionUtil.java 469 2015-02-04 16:36:32Z nagashiba $ */

import java.util.Collection;

/**
 * コレクションに対する共通処理を行います。
 * 
 * @author <a href="mailto:nagashiba@adv-co.com">Satoshi Nagashiba</a>
 * @version $Revision: 469 $ $Date: 2015-02-05 01:36:32 +0900 (木, 05 2 2015) $
 */
public final class CollectionUtil {

	public static final String EMPTY = "";

	/**
	 * コレクションが空であるか確認します。
	 * 
	 * @param collection
	 *            コレクション
	 * @return 空の場合 true を返します
	 */
	@SuppressWarnings("rawtypes")
	public static boolean isEmpty(Collection collection) {
		return collection == null || collection.size() == 0;
	}

	/**
	 * コレクションが空ではないか確認します。
	 * 
	 * @param collection
	 *            コレクション
	 * @return 空ではない場合 true を返します
	 */
	@SuppressWarnings("rawtypes")
	public static boolean isNotEmpty(Collection collection) {
		return (!isEmpty(collection));
	}
}
