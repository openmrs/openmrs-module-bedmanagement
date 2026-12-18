/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.service;

import org.openmrs.annotation.Authorized;
import org.openmrs.api.OpenmrsService;
import org.openmrs.module.bedmanagement.entity.Bed;
import org.openmrs.module.bedmanagement.entity.BedTag;
import org.openmrs.module.bedmanagement.entity.BedTagMap;

public interface BedTagMapService extends OpenmrsService {
	
	@Authorized(value = { "Edit Bed Tags", "Get Bed Tags", "Get Beds" }, requireAll = true)
	BedTagMap save(BedTagMap bedTagMap);
	
	@Authorized(value = { "Edit Bed Tags", "Get Bed Tags", "Get Beds" }, requireAll = true)
	void delete(BedTagMap bedTagMap, String reason);
	
	@Authorized(value = { "Get Bed Tags", "Get Beds" }, requireAll = true)
	BedTagMap getBedTagMapByUuid(String bedTagMapUuid);
	
	@Authorized(value = { "Get Bed Tags", "Get Beds" }, requireAll = true)
	BedTagMap getBedTagMapWithBedAndTag(Bed bed, BedTag bedTag);
	
	@Authorized(value = { "Get Bed Tags", "Get Beds" }, requireAll = true)
	BedTag getBedTagByUuid(String bedTagUuid);
}
