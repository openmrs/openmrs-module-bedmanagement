/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.exception;

import org.openmrs.api.APIException;
import org.openmrs.module.bedmanagement.entity.Bed;

/**
 * Indicates the user tried to perform some action that is invalid because the bed is occupied
 */
public class BedOccupiedException extends APIException {
	
	private Bed bed;
	
	public BedOccupiedException(Bed bed) {
		this.bed = bed;
	}
	
	@Override
	public String getMessage() {
		return "Cannot perform action on an occupied bed: " + bed.getBedNumber() + " (" + bed.getUuid() + ")";
	}
}
