/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.dto;

/* $Id: RouteDto.java 469 2015-02-04 16:36:32Z nagashiba $ */

import java.io.Serializable;
import java.util.Map;

/**
 * 
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 469 $ $Date: 2015-02-05 01:36:32 +0900 (木, 05 2 2015) $
 */
public class RouteDto implements Serializable {
	private static final long serialVersionUID = 8146709634185146453L;

	public Integer busId;
	public String fromto;
	public Map<String, String> fromMap;
	public Map<String, String> toMap;
}
