/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement;

import org.openmrs.Location;

import java.util.List;

/**
 * Maps to resource for location table in openmrs database. Essentially a delegate for the
 * AdmissionLocationResource
 */

public class AdmissionLocation {
	
	private long totalBeds;
	
	private long occupiedBeds;
	
	private Location ward;
	
	private List<BedLayout> bedLayouts;
	
	public Location getWard() {
		return ward;
	}
	
	public void setWard(Location ward) {
		this.ward = ward;
	}
	
	public long getTotalBeds() {
		return totalBeds;
	}
	
	public long getOccupiedBeds() {
		return occupiedBeds;
	}
	
	public void setTotalBeds(long totalBeds) {
		this.totalBeds = totalBeds;
	}
	
	public void setOccupiedBeds(long occupiedBeds) {
		this.occupiedBeds = occupiedBeds;
	}
	
	public void setBedLayouts(List<BedLayout> bedLayouts) {
		this.bedLayouts = bedLayouts;
	}
	
	public List<BedLayout> getBedLayouts() {
		return bedLayouts;
	}
	
	@Override
	public String toString() {
		return "AdmissionLocation{" + "totalBeds=" + totalBeds + ", occupiedBeds=" + occupiedBeds + ", ward=" + ward + '}';
	}
}
