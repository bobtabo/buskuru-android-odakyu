/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.parse;

/**
 * PlayストアHTMLを解析するクラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 469 $ $Date: 2015-02-05 01:36:32 +0900 (木, 05 2 2015) $
 */
public class PlayStoreParser extends BaseHtmlParser {

	/**
	 * {@inheritDoc}
	 */
	@Override
	public String parseString(String html) {
		int start = html.indexOf("<div class=\"content\" itemprop=\"softwareVersion\">");
		int end = html.indexOf("</div>", start);
		if (start > -1 && end > -1) {
			html = html.substring(start, end + "</div>".length());
			html = html.replaceAll("<div class=\"content\" itemprop=\"softwareVersion\">", "");
			html = html.replaceAll("</div>", "");
			html = html.replaceAll(" ", "");
		}

		return html;
	}
}
