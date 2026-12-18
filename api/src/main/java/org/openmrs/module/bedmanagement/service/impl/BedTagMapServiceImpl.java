/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.service.impl;

import org.openmrs.api.APIException;
import org.openmrs.api.context.Context;
import org.openmrs.api.impl.BaseOpenmrsService;
import org.openmrs.module.bedmanagement.dao.BedTagMapDao;
import org.openmrs.module.bedmanagement.entity.Bed;
import org.openmrs.module.bedmanagement.entity.BedTag;
import org.openmrs.module.bedmanagement.entity.BedTagMap;
import org.openmrs.module.bedmanagement.service.BedTagMapService;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Transactional
public class BedTagMapServiceImpl extends BaseOpenmrsService implements BedTagMapService {
	
	BedTagMapDao bedTagMapDao;
	
	public void setDao(BedTagMapDao dao) {
		this.bedTagMapDao = dao;
	}
	
	@Override
	@Transactional
	public BedTagMap save(BedTagMap bedTagMap) {
		if (getBedTagMapWithBedAndTag(bedTagMap.getBed(), bedTagMap.getBedTag()) != null) {
			throw new APIException("Tag Already Present For Bed");
		}
		return bedTagMapDao.saveOrUpdate(bedTagMap);
	}
	
	@Override
	@Transactional
	public void delete(BedTagMap bedTagMap, String reason) {
		bedTagMap.setVoided(true);
		bedTagMap.setDateVoided(new Date());
		bedTagMap.setVoidReason(reason);
		bedTagMap.setVoidedBy(Context.getAuthenticatedUser());
		bedTagMapDao.saveOrUpdate(bedTagMap);
	}
	
	@Override
	@Transactional(readOnly = true)
	public BedTagMap getBedTagMapByUuid(String bedTagMapUuid) {
		return bedTagMapDao.getBedTagMapByUuid(bedTagMapUuid);
	}
	
	@Override
	@Transactional(readOnly = true)
	public BedTagMap getBedTagMapWithBedAndTag(Bed bed, BedTag bedTag) {
		return bedTagMapDao.getBedTagMapWithBedAndTag(bed, bedTag);
	}
	
	@Override
	@Transactional(readOnly = true)
	public BedTag getBedTagByUuid(String bedTagUuid) {
		return bedTagMapDao.getBedTagByUuid(bedTagUuid);
	}
}
