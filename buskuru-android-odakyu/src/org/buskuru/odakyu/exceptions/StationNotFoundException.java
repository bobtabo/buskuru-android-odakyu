/*
 * BusKuru is a Busnavi program developed by BobTabo.
 * 
 * Copyright (c) 2011 BobTabo. All Rights Reserved.
 */
package org.buskuru.odakyu.exceptions;

/* $Id: StationNotFoundException.java 469 2015-02-04 16:36:32Z nagashiba $ */

/**
 * 該当バス停が見つからない場合にスローされる例外クラスです。
 * 
 * @author <a href="mailto:bobtabo.buhibuhi@gmail.com">Satoshi Nagashiba</a>
 * @version $Revision: 469 $ $Date: 2015-02-05 01:36:32 +0900 (木, 05 2 2015) $
 */
public class StationNotFoundException extends RuntimeException {

	/** 　シリアルバージョンID　 */
	private static final long serialVersionUID = 8080156003121348364L;

	/**
	 * コンストラクタ
	 */
	public StationNotFoundException() {
		super();
	}

	/**
	 * コンストラクタ
	 * 
	 * @param s
	 */
	public StationNotFoundException(String s) {
		super(s);
	}

	/**
	 * コンストラクタ
	 * 
	 * @param s
	 * @param throwable
	 */
	public StationNotFoundException(String s, Throwable throwable) {
		super(s, throwable);
	}

	/**
	 * コンストラクタ
	 * 
	 * @param throwable
	 */
	public StationNotFoundException(Throwable throwable) {
		super(throwable);
	}
}
