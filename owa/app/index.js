/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
import React from 'react';
import ReactDOM from 'react-dom';
import {addLocaleData} from 'react-intl';
import App from './components/app';
import {BrowserRouter} from 'react-router-dom';
import _ from 'lodash';

import LocaleHelper from 'utilities/localeHelper';
async function render() {
    let localeHelper = new LocaleHelper();
    let defaultLocale = await localeHelper.getDefaultLocale();
    let localeData = await localeHelper.fetchLocales();
    let localeCode = localeData.localeCode;
    let allowedLocales = [];
    _.each(localeData.allowedLocales, (locale) => {
        let code = localeHelper.getLocaleCode(locale);
        let reactLocaleData = require('react-intl/locale-data/' + code);
        addLocaleData([...reactLocaleData]);
        allowedLocales.push(code);
    });

    ReactDOM.render(
        <BrowserRouter>
            <App localeCode={localeCode} allowedLocales={allowedLocales} defaultLocale={defaultLocale} />
        </BrowserRouter>,
        document.getElementById('app')
    );
}

render();
