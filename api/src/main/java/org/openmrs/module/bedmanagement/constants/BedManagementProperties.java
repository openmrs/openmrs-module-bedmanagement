/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.constants;

import org.openmrs.api.context.Context;
import java.util.Properties;

public class BedManagementProperties {
	
	private static Properties properties;
	
	final static String KEY_APP_BASE_URL = "owa.appBaseUrl";
	
	public static void initalize() {
		properties = new Properties();
		String appBaseUrl = Context.getAdministrationService().getGlobalProperty(KEY_APP_BASE_URL) != null
		        ? Context.getAdministrationService().getGlobalProperty(KEY_APP_BASE_URL)
		        : "/owa";
		properties.put("appBaseUrl", appBaseUrl);
	}
	
	public static String getProperty(String key) {
		return properties.getProperty(key);
	}
}
