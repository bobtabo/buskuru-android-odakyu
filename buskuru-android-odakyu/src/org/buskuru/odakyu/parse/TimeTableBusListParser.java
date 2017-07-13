/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.parse;

/* $Id: TimeTableBusListParser.java 482 2015-02-07 11:54:34Z nagashiba $ */

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.buskuru.odakyu.util.StringUtil;
import org.htmlcleaner.CleanerProperties;
import org.htmlcleaner.HtmlCleaner;
import org.htmlcleaner.TagNode;

/**
 * 時刻表／バスリストHTMLを解析するクラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 482 $ $Date: 2015-02-07 20:54:34 +0900 (土, 07 2 2015) $
 */
public class TimeTableBusListParser extends BaseHtmlParser {
	private String _stationId = null;
	private String _stationName = null;

	/**
	 * コンストラクタ。
	 * 
	 * @param stationId
	 *            バス停ID
	 * @param stationName
	 *            バス停名
	 */
	public TimeTableBusListParser(String stationId, String stationName) {
		super();

		_stationId = stationId;
		_stationName = stationName;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public List<Map<String, String>> parseList(String html) {
		List<Map<String, String>> result = new ArrayList<Map<String, String>>();
		try {
			int start = html.indexOf("<ul class=\"route-list\">");
			int end = html.indexOf("</ul>", start);
			if (start > -1 && end > -1) {
				html = html.substring(start, end + "</ul>".length());
				html = html.replaceAll("<ul class=\"route-list\">", "");
				html = html.replaceAll("</ul>", "");
				html = html.replaceAll("<li>", "");
				html = html.replaceAll("</li>", "");
				html = html.replaceAll("<table class=\"route-table\">", "");
				html = html.replaceAll("</table>", "");
				html = html.replaceAll("<tbody>", "");
				html = html.replaceAll("</tbody>", "");
				html = html.replaceAll("link-cell ", "");
				html = html
						.replaceAll("class=\"ui-btn ui-btn-inline ui-shadow ui-corner-all\"", "");
				html = html.replaceAll("\t", "");

				StringBuilder builder = new StringBuilder();
				String[] htmls = StringUtil.split(html, "\n");
				for (String s : htmls) {
					builder.append(s.trim());
				}

				html = builder.toString();
				html = html.replaceAll("\n", "");
				html = html.trim();
				html = html.replaceAll("</tr><tr><td class=\"route-message note\" colspan=\"3\">",
						"<td class=\"message\">");
				html = html.replaceAll("<br>", "\n");
				result = htmlCleaner("<table>" + html + "</table>");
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
	 * @return バス停マップのリスト
	 * @throws MalformedURLException
	 *             不正な形式の URL が見つかったことを示すためにスローされる例外です
	 * @throws IOException
	 *             I/O例外
	 */
	@SuppressWarnings({ "unchecked" })
	protected List<Map<String, String>> htmlCleaner(String html) throws MalformedURLException,
			IOException {
		List<Map<String, String>> result = new ArrayList<Map<String, String>>();

		CleanerProperties props = new CleanerProperties();
		HtmlCleaner htmlCleaner = new HtmlCleaner(props);

		TagNode tagNode = htmlCleaner.clean(html);

		List<TagNode> trList = tagNode.getElementListByName("tr", true);
		for (TagNode tr : trList) {
			List<TagNode> tdList = tr.getElementListByName("td", true);
			Map<String, String> map = new HashMap<String, String>();
			for (TagNode td : tdList) {
				if ("stop-name".equals(td.getAttributeByName("class"))) {
					map.put("name", td.getText().toString());
					continue;
				}
				if ("dia".equals(td.getAttributeByName("class"))) {
					List<TagNode> aList = td.getElementListByName("a", true);
					for (TagNode a : aList) {
						String link = a.getAttributeByName("href");
						link = link.replaceFirst("../", "");
						link = link.replaceAll("/", "");
						map.put("link", link);
						break;
					}
				}

				if ("message".equals(td.getAttributeByName("class"))) {
					map.put("message", td.getText().toString());
				}

				if (map.containsKey("message")) {
					map.put("stationId", _stationId);
					map.put("stationName", _stationName);
					result.add(map);
					break;
				}
			}
		}

		return result;
	}
}
