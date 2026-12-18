/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.entity;

import org.openmrs.BaseOpenmrsData;

public class BedTagMap extends BaseOpenmrsData {
	
	private Integer id;
	
	private Bed bed;
	
	private BedTag bedTag;
	
	public Integer getId() {
		return id;
	}
	
	public void setId(Integer id) {
		this.id = id;
	}
	
	public Bed getBed() {
		return bed;
	}
	
	public void setBed(Bed bed) {
		this.bed = bed;
	}
	
	public BedTag getBedTag() {
		return bedTag;
	}
	
	public void setBedTag(BedTag bedTag) {
		this.bedTag = bedTag;
	}
}
