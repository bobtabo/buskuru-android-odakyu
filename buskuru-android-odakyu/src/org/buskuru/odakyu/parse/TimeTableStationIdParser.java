/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.parse;

/* $Id: TimeTableStationIdParser.java 477 2015-02-06 18:54:38Z nagashiba $ */

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.buskuru.odakyu.util.StringUtil;
import org.htmlcleaner.CleanerProperties;
import org.htmlcleaner.HtmlCleaner;
import org.htmlcleaner.TagNode;

/**
 * 時刻表／バス停HTMLを解析するクラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 477 $ $Date: 2015-02-07 03:54:38 +0900 (土, 07 2 2015) $
 */
public class TimeTableStationIdParser extends BaseHtmlParser {
	private String _target;

	/**
	 * コンストラクタ。
	 * 
	 * @param target
	 *            対象バス停名
	 */
	public TimeTableStationIdParser(String target) {
		_target = target;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Map<String, String> parse(String html) {
		Map<String, String> result = null;
		try {
			String value = null;
			int start = html.indexOf("<select name=\"DSMK\"");
			int end = html.indexOf("</select>", start);
			if (start > -1 && end > -1) {
				html = html.substring(start, end + "</select>".length());
				html = html.replaceAll("\t", "");
				html = html.replaceAll("\n", "");
				value = htmlCleaner(html);
			}

			if (StringUtil.isEmpty(value)) {
				start = html.indexOf("document.SubmitForm.DSMK.value");
				end = html.indexOf(";", start);
				if (start > -1 && end > -1) {
					html = html.substring(start, end + ";".length());
					html = html.replaceAll("document.SubmitForm.DSMK.value", "");
					html = html.replaceAll("=", "");
					html = html.replaceAll(";", "");
					html = html.replaceAll("\"", "");
					html = html.replaceAll(" ", "");
					value = html.trim();
				}
			}

			if (StringUtil.isNotEmpty(value)) {
				result = new HashMap<String, String>();
				result.put("name", _target);
				result.put("link", value);
			}
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

		return result;
	}

	/**
	 * HTMLを解析し、バス停マップを作成します。
	 * 
	 * @param html
	 *            HTML
	 * @return バス停コード
	 * @throws MalformedURLException
	 *             不正な形式の URL が見つかったことを示すためにスローされる例外です
	 * @throws IOException
	 *             I/O例外
	 */
	@SuppressWarnings("unchecked")
	protected String htmlCleaner(String html) throws MalformedURLException, IOException {
		String result = null;
		CleanerProperties props = new CleanerProperties();
		HtmlCleaner htmlCleaner = new HtmlCleaner(props);

		TagNode tagNode = htmlCleaner.clean(html);

		List<TagNode> optionList = tagNode.getElementListByName("option", true);
		for (TagNode option : optionList) {
			String value = option.getAttributeByName("value");
			String text = option.getText().toString();
			String str = StringUtil.remove(text, _target);
			if (StringUtil.isEmpty(str)) {
				result = value;
				break;
			}
		}

		return result;
	}
}
