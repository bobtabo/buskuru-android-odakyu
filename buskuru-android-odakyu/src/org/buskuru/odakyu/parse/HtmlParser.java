/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.parse;

/* $Id: HtmlParser.java 469 2015-02-04 16:36:32Z nagashiba $ */

import java.util.List;
import java.util.Map;

/**
 * HTML解析機能を提供するインターフェースです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 469 $ $Date: 2015-02-05 01:36:32 +0900 (木, 05 2 2015) $
 */
public interface HtmlParser<K, V> {

	/**
	 * HTMLを解析します。
	 * 
	 * @param html
	 *            HTMLソース
	 * @return 解析結果マップ
	 */
	public Map<K, V> parse(String html);

	/**
	 * HTMLを解析します。
	 * 
	 * @param html
	 *            HTMLソース
	 * @return 解析結果マップ
	 */
	public List<Map<K, V>> parseList(String html);

	/**
	 * HTMLを解析します。
	 * 
	 * @param html
	 *            HTMLソース
	 * @return 解析結果
	 */
	public String parseString(String html);

	/**
	 * HTMLを解析します。
	 * 
	 * @param html
	 *            HTMLソース
	 * @return 解析結果
	 */
	public String[] parseStrings(String html);
}
