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

import io.swagger.models.Model;
import io.swagger.models.ModelImpl;
import io.swagger.models.properties.StringProperty;
import org.openmrs.api.context.Context;
import org.openmrs.module.bedmanagement.entity.BedTagMap;
import org.openmrs.module.bedmanagement.service.BedTagMapService;
import org.openmrs.module.webservices.rest.web.RequestContext;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.annotation.PropertyGetter;
import org.openmrs.module.webservices.rest.web.annotation.Resource;
import org.openmrs.module.webservices.rest.web.representation.CustomRepresentation;
import org.openmrs.module.webservices.rest.web.representation.DefaultRepresentation;
import org.openmrs.module.webservices.rest.web.representation.FullRepresentation;
import org.openmrs.module.webservices.rest.web.representation.RefRepresentation;
import org.openmrs.module.webservices.rest.web.representation.Representation;
import org.openmrs.module.webservices.rest.web.resource.impl.DataDelegatingCrudResource;
import org.openmrs.module.webservices.rest.web.resource.impl.DelegatingResourceDescription;
import org.openmrs.module.webservices.rest.web.response.ResourceDoesNotSupportOperationException;
import org.openmrs.module.webservices.rest.web.response.ResponseException;

@Resource(name = RestConstants.VERSION_1 + "/bedTagMap", supportedClass = BedTagMap.class, supportedOpenmrsVersions = {
        "1.9.* - 9.*" })
public class BedTagMapResource extends DataDelegatingCrudResource<BedTagMap> {
	
	@Override
	public BedTagMap getByUniqueId(String uniqueId) {
		BedTagMapService bedTagMapService = Context.getService(BedTagMapService.class);
		return bedTagMapService.getBedTagMapByUuid(uniqueId);
	}
	
	@Override
	protected void delete(BedTagMap delegate, String reason, RequestContext context) throws ResponseException {
		BedTagMapService bedTagMapService = Context.getService(BedTagMapService.class);
		bedTagMapService.delete(delegate, reason);
	}
	
	@Override
	public BedTagMap newDelegate() {
		return new BedTagMap();
	}
	
	@Override
	public BedTagMap save(BedTagMap delegate) {
		return Context.getService(BedTagMapService.class).save(delegate);
	}
	
	@Override
	public void purge(BedTagMap delegate, RequestContext context) throws ResponseException {
		throw new ResourceDoesNotSupportOperationException("purge not allowed on bedTagMap resource");
	}
	
	@Override
	public DelegatingResourceDescription getRepresentationDescription(Representation rep) {
		if (rep instanceof CustomRepresentation) {
			return null;
		}
		DelegatingResourceDescription description = new DelegatingResourceDescription();
		description.addProperty("uuid");
		if (rep instanceof DefaultRepresentation || rep instanceof FullRepresentation) {
			description.addProperty("bedTag", Representation.DEFAULT);
		}
		if (rep instanceof FullRepresentation) {
			description.addProperty("bed", Representation.REF);
		}
		return description;
	}
	
	@Override
	public DelegatingResourceDescription getCreatableProperties() {
		DelegatingResourceDescription delegatingResourceDescription = new DelegatingResourceDescription();
		delegatingResourceDescription.addRequiredProperty("bed");
		delegatingResourceDescription.addRequiredProperty("bedTag");
		return delegatingResourceDescription;
	}
	
	@Override
	public Model getGETModel(Representation rep) {
		ModelImpl modelImpl = ((ModelImpl) super.getGETModel(rep));
		if (rep instanceof DefaultRepresentation || rep instanceof RefRepresentation) {
			modelImpl.property("uuid", new StringProperty());
		}
		return modelImpl;
	}
	
	@Override
	public Model getCREATEModel(Representation rep) {
		return new ModelImpl().property("bed", new StringProperty()).property("bedTag", new StringProperty());
	}
	
	@PropertyGetter("display")
	public String getDisplayString(BedTagMap bedTagMap) {
		return bedTagMap.getBedTag().getName();
	}
}
