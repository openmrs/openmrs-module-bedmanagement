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
import org.openmrs.module.bedmanagement.BedDetails;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.resource.api.PageableResult;
import org.openmrs.module.webservices.rest.web.resource.api.SearchConfig;
import org.openmrs.module.webservices.rest.web.resource.api.SearchHandler;
import org.openmrs.module.webservices.rest.web.resource.api.SearchQuery;
import org.openmrs.module.webservices.rest.web.resource.impl.NeedsPaging;
import org.openmrs.module.webservices.rest.web.response.ResponseException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class BedDetailsResourceSearchHandler implements SearchHandler {
	
	@Override
	public SearchConfig getSearchConfig() {
		String description = "Allows you to fetch bed details of a patient by visit uuid, even if the patient is discharged";
		SearchQuery searchQuery = new SearchQuery.Builder(description).withRequiredParameters("visitUuid").build();
		return new SearchConfig("bedDetailsFromVisit", RestConstants.VERSION_1 + "/beds", Arrays.asList("1.10.* - 9.*"),
		        searchQuery);
	}
	
	@Override
	public PageableResult search(RequestContext requestContext) throws ResponseException {
		String visitUuid = requestContext.getParameter("visitUuid");
		BedDetails bedDetails = Context.getService(BedManagementService.class).getLatestBedDetailsByVisit(visitUuid);
		List<BedDetails> ret = Collections.emptyList();
		if (bedDetails != null) {
			ret = Collections.singletonList(bedDetails);
		}
		return new NeedsPaging<>(ret, requestContext);
	}
	
}
