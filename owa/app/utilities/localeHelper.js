/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
import axios from 'axios';

import UrlHelper from 'utilities/urlHelper';

require('babel-polyfill');
const urlHelper = new UrlHelper();
const i18nIsoCodes = require('i18n-iso-639-1');
export default class LocaleHelper {
    fetchLocales = async () => {
        const response = await axios.get(urlHelper.apiBaseUrl() + '/session');
        return {
            localeCode: response.data.locale ? this.getLocaleCode(response.data.locale) : 'en',
            allowedLocales: response.data.allowedLocales ? response.data.allowedLocales : ['en']
        };
    };

    getLocaleCode = (locale) => {
        return locale.toLowerCase().split(/[_-]+/)[0];
    };

    getNativeNameByLocaleCode = (locale) => {
        return i18nIsoCodes.getNativeName(locale);
    };

    getDefaultLocale = async () => {
        let appConfig = await axios.get(urlHelper.owaPath() + '/manifest.webapp');
        return appConfig.data.default_locale;
    };
}
