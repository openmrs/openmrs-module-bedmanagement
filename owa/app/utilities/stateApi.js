/*
 * This Source Code Form is subject to the terms of the Mozilla Public License,
 * v. 2.0. If a copy of the MPL was not distributed with this file, You can
 * obtain one at http://mozilla.org/MPL/2.0/. OpenMRS is also distributed under
 * the terms of the Healthcare Disclaimer located at http://openmrs.org/license.
 *
 * Copyright (C) OpenMRS Inc. OpenMRS is a registered trademark and the OpenMRS
 * graphic logo is a trademark of OpenMRS Inc.
 */
export default class StateApi {
    constructor(app) {
        this.app = app;
        this.contextData = {};
    }

    getContextData = () => {
        return this.contextData;
    };

    getContextDataByKey = (key) => {
        return typeof this.contextData[key] !== 'undefined' ? this.contextData[key] : null;
    };

    setContextData = (contexData) => {
        Object.assign(this.contextData, contexData);
    };

    setState = (stateChange) => {
        this.app.setState({
            ...stateChange
        });
    };

    getState = () => {
        return this.app.state;
    };

    getStateByKey = (key) => {
        return typeof this.app.state[key] !== 'undefined' ? this.app.state[key] : null;
    };
}
