/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.dao.impl;

import org.hibernate.SessionFactory;
import org.hibernate.Session;
import org.openmrs.module.bedmanagement.entity.Bed;
import org.openmrs.module.bedmanagement.entity.BedTag;
import org.openmrs.module.bedmanagement.entity.BedTagMap;
import org.openmrs.module.bedmanagement.dao.BedTagMapDao;

public class BedTagMapDaoImpl implements BedTagMapDao {
	
	SessionFactory sessionFactory;
	
	public void setSessionFactory(SessionFactory sessionFactory) {
		this.sessionFactory = sessionFactory;
	}
	
	@Override
	public BedTagMap saveOrUpdate(BedTagMap bedTagMap) {
		Session session = this.sessionFactory.getCurrentSession();
		session.saveOrUpdate(bedTagMap);
		session.flush();
		return bedTagMap;
	}
	
	@Override
	public BedTagMap getBedTagMapByUuid(String bedTagMapUuid) {
		return (BedTagMap) sessionFactory.getCurrentSession()
		        .createQuery("from BedTagMap where uuid = :uuid and voided =:voided").setParameter("uuid", bedTagMapUuid)
		        .setParameter("voided", false).uniqueResult();
	}
	
	@Override
	public BedTag getBedTagByUuid(String bedTagUuid) {
		return (BedTag) sessionFactory.getCurrentSession().createQuery("from BedTag where uuid = :uuid")
		        .setParameter("uuid", bedTagUuid).uniqueResult();
	}
	
	@Override
	public BedTagMap getBedTagMapWithBedAndTag(Bed bed, BedTag bedTag) {
		return (BedTagMap) sessionFactory.getCurrentSession()
		        .createQuery("from BedTagMap where bed = :bed and bedTag = :bedTag and voided =:voided")
		        .setParameter("bed", bed).setParameter("bedTag", bedTag).setParameter("voided", false).uniqueResult();
	}
}
