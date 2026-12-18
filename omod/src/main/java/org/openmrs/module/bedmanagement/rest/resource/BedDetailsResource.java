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

import org.openmrs.Encounter;
import org.openmrs.Patient;
import org.openmrs.api.context.Context;
import org.openmrs.module.bedmanagement.BedDetails;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.openmrs.module.webservices.rest.SimpleObject;
import org.openmrs.module.webservices.rest.web.ConversionUtil;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.Resource;
import org.openmrs.module.webservices.rest.web.representation.DefaultRepresentation;
import org.openmrs.module.webservices.rest.web.representation.FullRepresentation;
import org.openmrs.module.webservices.rest.web.representation.RefRepresentation;
import org.openmrs.module.webservices.rest.web.representation.Representation;
import org.openmrs.module.webservices.rest.web.resource.api.PageableResult;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingCrudResource;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingResourceDescription;
import org.openmrs.module.webservices.rest.web.resource.impl.NeedsPaging;
import org.openmrs.module.webservices.rest.web.response.ResourceDoesNotSupportOperationException;
import org.openmrs.module.webservices.rest.web.response.ResponseException;

import java.util.Collections;
import java.util.List;

@Resource(name = RestConstants.VERSION_1 + "/beds", supportedClass = BedDetails.class, supportedOpenmrsVersions = {
        "1.9.* - 9.*" })
public class BedDetailsResource extends DelegatingCrudResource<BedDetails> {
	
	@Override
	public BedDetails getByUniqueId(String id) {
		BedDetails bedDetails = getBedManagementService().getBedDetailsById(id);
		if (bedDetails == null) {
			bedDetails = getBedManagementService().getBedDetailsByUuid(id);
		}
		return bedDetails;
	}
	
	@Override
	public void delete(String id, String reason, RequestContext requestContext) throws ResponseException {
		String patientUuid = requestContext.getParameter("patientUuid");
		getBedManagementService().unAssignPatientFromBed(Context.getPatientService().getPatientByUuid(patientUuid));
	}
	
	@Override
	protected void delete(BedDetails bedDetails, String s, RequestContext requestContext) throws ResponseException {
		// we use the (String, String, RequestContext) method instead to avoid the error
		// reported here: https://openmrs.atlassian.net/browse/BED-14
		throw new ResourceDoesNotSupportOperationException("not supported");
	}
	
	@Override
	public BedDetails newDelegate() {
		return new BedDetails();
	}
	
	@Override
	public BedDetails save(BedDetails bedDetails) {
		throw new ResourceDoesNotSupportOperationException("save of bed not supported");
	}
	
	@Override
	public void purge(BedDetails bedDetails, RequestContext requestContext) throws ResponseException {
		throw new ResourceDoesNotSupportOperationException("purge of bed not supported");
	}
	
	@Override
	public DelegatingResourceDescription getRepresentationDescription(Representation rep) {
		if ((rep instanceof DefaultRepresentation) || (rep instanceof RefRepresentation)) {
			DelegatingResourceDescription description = new DelegatingResourceDescription();
			description.addProperty("bedId", "bedId");
			description.addProperty("bedNumber", "bedNumber");
			description.addProperty("bedType");
			description.addProperty("physicalLocation", Representation.DEFAULT);
			description.addProperty("patients", Representation.DEFAULT);
			return description;
		}
		if ((rep instanceof FullRepresentation)) {
			DelegatingResourceDescription description = new DelegatingResourceDescription();
			description.addProperty("bedId", Representation.FULL);
			description.addProperty("bedNumber", Representation.FULL);
			description.addProperty("bedType");
			description.addProperty("physicalLocation", Representation.FULL);
			description.addProperty("patients", Representation.FULL);
			return description;
		}
		return null;
	}
	
	@Override
	public Object update(String bedId, SimpleObject propertiesToUpdate, RequestContext context) throws ResponseException {
		Patient patient = Context.getPatientService().getPatientByUuid((String) propertiesToUpdate.get("patientUuid"));
		Object encounterUuid = propertiesToUpdate.get("encounterUuid");
		Encounter encounter = null;
		if (encounterUuid != null) {
			encounter = Context.getEncounterService().getEncounterByUuid((String) encounterUuid);
		}
		BedDetails bedRes = getBedManagementService().assignPatientToBed(patient, encounter, bedId);
		return ConversionUtil.convertToRepresentation(bedRes, Representation.DEFAULT);
	}
	
	@Override
	protected PageableResult doSearch(RequestContext context) {
		String patientUuid = context.getParameter("patientUuid");
		Patient patient = Context.getPatientService().getPatientByUuid(patientUuid);
		BedDetails bedDetails = getBedManagementService().getBedAssignmentDetailsByPatient(patient);
		List<BedDetails> ret = Collections.emptyList();
		if (bedDetails != null && bedDetails.getBedId() != 0) {
			ret = Collections.singletonList(bedDetails);
		}
		return new NeedsPaging<>(ret, context);
	}
	
	BedManagementService getBedManagementService() {
		return Context.getService(BedManagementService.class);
	}
}
