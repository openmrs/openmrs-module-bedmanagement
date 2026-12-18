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
import PropTypes from 'prop-types';

import AdmissionLocationHelper from 'utilities/admissionLocationHelper';

require('./breadcrumb.css');
export default class Breadcrumb extends React.PureComponent {
    constructor(props, context) {
        super(props, context);
        this.intl = context.intl;
        this.admissionLocationHelper = new AdmissionLocationHelper();
        this.breadcrumbLocations = this.breadcrumbLocations.bind(this);
        this.clickHandler = this.clickHandler.bind(this);
    }

    breadcrumbLocations() {
        return this.admissionLocationHelper.navigateUpToHigherLevel(
            this.props.admissionLocationFunctions.getAdmissionLocations(),
            [],
            this.props.activeUuid
        );
    }

    clickHandler(event, locationUuid) {
        event.preventDefault();
        this.props.admissionLocationFunctions.setActiveLocationUuid(locationUuid);
    }

    render() {
        return (
            <ul className="breadcrumb-section">
                <li>
                    <a
                        href="javascript:void(0)"
                        onClick={(e) => this.clickHandler(e, null)}
                        title="Admission Locations">
                        {this.intl.formatMessage({id: 'ADMISSION_LOCATIONS'})}
                    </a>
                </li>
                {this.breadcrumbLocations().map((admissionLocation, key) => (
                    <li key={key}>
                        <a
                            href="javascript:void(0)"
                            onClick={(e) => this.clickHandler(e, admissionLocation.uuid)}
                            title={admissionLocation.name}>
                            {admissionLocation.name}
                        </a>
                    </li>
                ))}
            </ul>
        );
    }
}

Breadcrumb.propTypes = {
    activeUuid: PropTypes.string,
    admissionLocationFunctions: PropTypes.object.isRequired
};

Breadcrumb.contextTypes = {
    intl: PropTypes.object
};
