/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
package org.openmrs.module.bedmanagement.rest.resource;

import org.openmrs.api.context.Context;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.Resource;
import org.openmrs.module.webservices.rest.web.representation.DefaultRepresentation;
import org.openmrs.module.webservices.rest.web.representation.FullRepresentation;
import org.openmrs.module.webservices.rest.web.representation.RefRepresentation;
import org.openmrs.module.webservices.rest.web.representation.Representation;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingCrudResource;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingResourceDescription;
import org.openmrs.module.webservices.rest.web.response.ResourceDoesNotSupportOperationException;
import org.openmrs.module.webservices.rest.web.response.ResponseException;

import java.util.Arrays;
import java.util.List;

@Resource(name = RestConstants.VERSION_1
        + "/bedPatientAssignment", supportedClass = BedPatientAssignment.class, supportedOpenmrsVersions = { "1.9.* - 9.*" })
public class BedPatientAssignmentResource extends DelegatingCrudResource<BedPatientAssignment> {
	
	@Override
	public List<Representation> getAvailableRepresentations() {
		return Arrays.asList(Representation.DEFAULT, Representation.FULL);
	}
	
	@Override
	public DelegatingResourceDescription getRepresentationDescription(Representation rep) {
		if ((rep instanceof DefaultRepresentation) || (rep instanceof RefRepresentation)) {
			DelegatingResourceDescription description = new DelegatingResourceDescription();
			description.addProperty("bed", Representation.DEFAULT);
			description.addProperty("patient", Representation.REF);
			description.addProperty("encounter", Representation.REF);
			return description;
		}
		
		if ((rep instanceof FullRepresentation)) {
			DelegatingResourceDescription description = new DelegatingResourceDescription();
			description.addProperty("bed", Representation.DEFAULT);
			description.addProperty("patient", Representation.REF);
			description.addProperty("encounter", Representation.FULL);
			return description;
		}
		return null;
		
	}
	
	@Override
	public BedPatientAssignment getByUniqueId(String uuid) {
		BedManagementService bedManagementService = (BedManagementService) Context
		        .getModuleOpenmrsServices(BedManagementService.class.getName()).get(0);
		return bedManagementService.getBedPatientAssignmentByUuid(uuid);
	}
	
	@Override
	protected void delete(BedPatientAssignment bedPatientAssignment, String s, RequestContext requestContext)
	        throws ResponseException {
		throw new ResourceDoesNotSupportOperationException("delete of bed patient assignment not supported");
	}
	
	@Override
	public void purge(BedPatientAssignment bedPatientAssignment, RequestContext requestContext) throws ResponseException {
		throw new ResourceDoesNotSupportOperationException("purge of bed patient assignment not supported");
	}
	
	@Override
	public DelegatingResourceDescription getCreatableProperties() throws ResourceDoesNotSupportOperationException {
		throw new ResourceDoesNotSupportOperationException("create of bed patient assignment not supported");
	}
	
	@Override
	public BedPatientAssignment newDelegate() {
		return new BedPatientAssignment();
	}
	
	@Override
	public BedPatientAssignment save(BedPatientAssignment bedPatientAssignment) {
		throw new ResourceDoesNotSupportOperationException("save of bed patient assignment not supported");
	}
}
