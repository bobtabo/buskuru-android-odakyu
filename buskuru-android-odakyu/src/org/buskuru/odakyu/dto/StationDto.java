/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.dto;

/* $Id: StationDto.java 469 2015-02-04 16:36:32Z nagashiba $ */

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 469 $ $Date: 2015-02-05 01:36:32 +0900 (木, 05 2 2015) $
 */
public class StationDto implements Serializable {
	private static final long serialVersionUID = 2400384159109814701L;

	public String fromto;
	public List<Map<String, String>> stationMapList;

	public Map<String, String> resultMap;
}
