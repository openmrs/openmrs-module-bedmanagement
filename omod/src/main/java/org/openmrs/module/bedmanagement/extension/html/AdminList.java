/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.extension.html;

import java.util.LinkedHashMap;
import java.util.Map;

import org.openmrs.api.context.Context;
import org.openmrs.module.Extension;
import org.openmrs.module.bedmanagement.constants.BedManagementProperties;
import org.openmrs.module.web.extension.AdministrationSectionExt;

/**
 * This class defines the links that will appear on the administration page under the
 * "bedmanagement.title" heading.
 */
public class AdminList extends AdministrationSectionExt {
	
	final String KEY_APP_BASE_URL = "owa.appBaseUrl";
	
	public Extension.MEDIA_TYPE getMediaType() {
		return Extension.MEDIA_TYPE.html;
	}
	
	public String getTitle() {
		return "bedmanagement.title";
	}
	
	/**
	 * @see AdministrationSectionExt#getLinks()
	 */
	public Map<String, String> getLinks() {
		LinkedHashMap<String, String> map = new LinkedHashMap<String, String>();
		String appBaseUrl = BedManagementProperties.getProperty("appBaseUrl");
		map.put(appBaseUrl + "/bedmanagement/admissionLocations.html", "bedmanagement.admissionLocations");
		map.put(appBaseUrl + "/bedmanagement/bedTypes.html", "bedmanagement.bedTypes");
		map.put(appBaseUrl + "/bedmanagement/bedTags.html", "bedmanagement.bedTags");
		return map;
	}
	
}
