/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
import UrlHelper from 'utilities/urlHelper';

const urlHelper = new UrlHelper();
require('components/__mocks__/location-mock');
describe('UrlHelper', () => {
    it('Should return valid values', () => {
        expect(urlHelper.originPath()).toEqual('https://192.168.33.10');
        expect(urlHelper.fullPath()).toEqual('/openmrs/owa/bedmanagement/admissionLocations.html');
        expect(urlHelper.owaPath()).toEqual('/openmrs/owa/bedmanagement');
    });
});
