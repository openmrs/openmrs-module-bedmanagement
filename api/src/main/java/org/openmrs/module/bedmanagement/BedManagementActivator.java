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

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.openmrs.api.context.Context;
import org.openmrs.module.BaseModuleActivator;
import org.openmrs.module.ModuleActivator;
import org.openmrs.module.bedmanagement.constants.BedManagementProperties;

import java.util.List;

/**
 * This class contains the logic that is run every time this module is either started or stopped.
 */
public class BedManagementActivator extends BaseModuleActivator {
	
	protected Log log = LogFactory.getLog(getClass());
	
	/**
	 * @see ModuleActivator#willRefreshContext()
	 */
	public void willRefreshContext() {
		log.info("Refreshing bedmanagement Module");
	}
	
	/**
	 * @see ModuleActivator#contextRefreshed()
	 */
	public void contextRefreshed() {
		log.info("bedmanagement Module refreshed");
	}
	
	/**
	 * @see ModuleActivator#willStart()
	 */
	public void willStart() {
		log.info("Starting bedmanagement Module");
	}
	
	/**
	 * @see ModuleActivator#started()
	 */
	public void started() {
		log.info("bedmanagement Module started");
		BedManagementProperties.initalize();
		for (BedManagementActivatorComponent c : getBedManagementActivatorComponents()) {
			c.started();
		}
	}
	
	/**
	 * @see ModuleActivator#willStop()
	 */
	public void willStop() {
		log.info("Stopping bedmanagement Module");
		for (BedManagementActivatorComponent c : getBedManagementActivatorComponents()) {
			c.willStop();
		}
	}
	
	/**
	 * @see ModuleActivator#stopped()
	 */
	public void stopped() {
		log.info("bedmanagement Module stopped");
	}
	
	protected List<BedManagementActivatorComponent> getBedManagementActivatorComponents() {
		return Context.getRegisteredComponents(BedManagementActivatorComponent.class);
	}
	
}
