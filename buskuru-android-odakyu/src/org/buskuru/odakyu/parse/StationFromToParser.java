/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.parse;

/* $Id: StationFromToParser.java 486 2015-02-08 10:29:36Z nagashiba $ */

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
 * 停留所選択HTMLを解析するクラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 486 $ $Date: 2015-02-08 19:29:36 +0900 (日, 08 2 2015) $
 */
public class StationFromToParser extends BaseHtmlParser {
	private String _from;
	private String _to;

	/**
	 * コンストラクタ。
	 * 
	 * @param to
	 *            TOバス停名
	 */
	public StationFromToParser(String from, String to) {
		_from = from;
		_to = to;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Map<String, String> parse(String html) {
		Map<String, String> result = new HashMap<String, String>();
		try {
			String fromHtml = null;
			String toHtml = null;
			int start = html.indexOf("<table summary=\"利用区間を指定して検索\" class=\"centerTbl\">");
			int end = html.indexOf("</table>", start);
			if (start > -1 && end > -1) {
				html = html.substring(start, end);
				html = html.replaceAll("\t", "");
				html = html.replaceAll("\n", "");
			}

			start = html.indexOf("<select name=\"DSMK\"");
			end = html.indexOf("</select>", start);
			if (start > -1 && end > -1) {
				fromHtml = html.substring(start, end);
				result.put("from", htmlCleaner(fromHtml, _from));
			}

			start = html.indexOf("<select name=\"ASMK\"");
			end = html.indexOf("</select>", start);
			if (start > -1 && end > -1) {
				toHtml = html.substring(start, end);
				result.put("to", htmlCleaner(toHtml, _to));
			}

			if (!result.containsKey("from")) {
				result.put("from", getValue(html, "DSMK"));
			}

			if (!result.containsKey("to")) {
				result.put("to", getValue(html, "ASMK"));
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
	 * @param target
	 *            対象バス停名
	 * @return バス停コード
	 * @throws MalformedURLException
	 *             不正な形式の URL が見つかったことを示すためにスローされる例外です
	 * @throws IOException
	 *             I/O例外
	 */
	@SuppressWarnings("unchecked")
	protected String htmlCleaner(String html, String target) throws MalformedURLException,
			IOException {
		String result = null;
		CleanerProperties props = new CleanerProperties();
		HtmlCleaner htmlCleaner = new HtmlCleaner(props);

		TagNode tagNode = htmlCleaner.clean(html);

		List<TagNode> optionList = tagNode.getElementListByName("option", true);
		for (TagNode option : optionList) {
			String value = option.getAttributeByName("value");
			String text = option.getText().toString();
			String str = StringUtil.remove(text, target);
			if (StringUtil.isEmpty(str)) {
				result = value;
				break;
			}
		}

		return result;
	}

	/**
	 * バス停IDを取得します。
	 * 
	 * @param html
	 *            HTML
	 * @param key
	 *            検索キー
	 * @return バス停ID
	 */
	private String getValue(String html, String key) {
		String result = null;

		String search = "document.SubmitForm." + key + ".value";
		int start = html.indexOf(search);
		int end = html.indexOf(";", start);
		if (start > -1 && end > -1) {
			html = html.substring(start, end + ";".length());
			html = html.replaceAll(search, "");
			html = html.replaceAll("=", "");
			html = html.replaceAll(";", "");
			html = html.replaceAll("\"", "");
			html = html.replaceAll(" ", "");
			result = html.trim();
		}

		return result;
	}
}
