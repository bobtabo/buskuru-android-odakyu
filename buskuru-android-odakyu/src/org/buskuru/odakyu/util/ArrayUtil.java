/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.util;

/* $Id: ArrayUtil.java 469 2015-02-04 16:36:32Z nagashiba $ */

import java.util.ArrayList;
import java.util.List;

/**
 * 配列のユーティリティクラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 469 $ $Date: 2015-02-05 01:36:32 +0900 (木, 05 2 2015) $
 */
public class ArrayUtil {

	/**
	 * 配列をリストに変換します。
	 * 
	 * @param array
	 *            配列
	 * @return リスト
	 */
	public static <E> List<E> toList(E... array) {
		List<E> result = new ArrayList<E>();
		for (E e : array) {
			result.add(e);
		}
		return result;
	}

	/**
	 * 配列および配列の全要素が Null であるか確認します。
	 * 
	 * @param array
	 *            配列
	 * @return 配列および配列の全要素が Null の場合 true を返します
	 */
	public static <E> boolean isEmpty(E... array) {
		if (array == null || array.length == 0) {
			return true;
		}

		boolean result = true;
		for (E e : array) {
			if (!"".equals(e == null ? "" : e.toString())) {
				result = false;
				break;
			}
		}

		return result;
	}

	/**
	 * 配列および配列の全要素が Null でないか確認します。
	 * 
	 * @param array
	 *            配列
	 * @return 配列および配列の全要素が Null でない場合 true を返します
	 */
	public static <E> boolean isNotEmpty(E... array) {
		return !isEmpty(array);
	}
}
