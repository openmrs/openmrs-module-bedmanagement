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

import Breadcrumb from 'components/admissionLocation/rightPanel/breadcrumb';
import LocationBlock from 'components/admissionLocation/rightPanel/locationBlock';
import BedLayout from 'components/admissionLocation/rightPanel/bedLayout';
import AdmissionLocationHelper from 'utilities/admissionLocationHelper';

require('./admissionLocationList.css');
export default class AdmissionLocationList extends React.Component {
    constructor(props, context) {
        super(props, context);

        this.intl = context.intl;
        this.admissionLocationHelper = new AdmissionLocationHelper();
        this.childAdmissionLocations = this.admissionLocationHelper.getChildAdmissionLocations(
            props.admissionLocationFunctions.getAdmissionLocations(),
            props.activeUuid
        );
        this.addWardClickHandler = this.addWardClickHandler.bind(this);
        this.getBody = this.getBody.bind(this);
    }

    componentWillUpdate(nextProps, nextState) {
        this.childAdmissionLocations = this.admissionLocationHelper.getChildAdmissionLocations(
            this.props.admissionLocationFunctions.getAdmissionLocations(),
            nextProps.activeUuid
        );
    }

    addWardClickHandler() {
        this.props.admissionLocationFunctions.setState({
            activePage: 'addEditLocation',
            pageData: {
                operation: 'add'
            },
            activeUuid: this.props.activeUuid
        });
    }

    getBody() {
        const managingLocationsEnabled = this.props.admissionLocationFunctions.isManagingLocationsEnabled();
        let addButtonMessage = this.intl.formatMessage({id: this.props.activeUuid == null ? 'ADD_ADMISSION_LOCATION' : 'ADD_WARD'});
        if (Object.keys(this.childAdmissionLocations).length == 0 && this.props.activeUuid == null) {
            return managingLocationsEnabled && (
                <span className="btn btn-primary" onClick={this.addWardClickHandler}>
                    <i className="icon fa fa-plus" aria-hidden="true" /> {addButtonMessage}
                </span>
            );
        } else if (Object.keys(this.childAdmissionLocations).length == 0) {
            return (
                <BedLayout
                    activeUuid={this.props.activeUuid}
                    admissionLocationFunctions={this.props.admissionLocationFunctions}
                />
            );
        } else {
            return (
                <div>
                    {Object.keys(this.childAdmissionLocations).map((key) => (
                        <LocationBlock
                            key={key}
                            admissionLocation={this.props.admissionLocationFunctions.getAdmissionLocationByUuid(key)}
                            admissionLocationFunctions={this.props.admissionLocationFunctions}
                        />
                    ))}
                    {managingLocationsEnabled &&
                        <span className="btn btn-primary" onClick={this.addWardClickHandler}>
                            <i className="icon fa fa-plus" aria-hidden="true" /> {addButtonMessage}
                        </span>
                    }
                </div>
            );
        }
    }

    render() {
        return (
            <div className="main-container">
                <Breadcrumb
                    activeUuid={this.props.activeUuid}
                    admissionLocationFunctions={this.props.admissionLocationFunctions}
                />
                <div className="main-block">{this.getBody()}</div>
            </div>
        );
    }
}

AdmissionLocationList.contextTypes = {
    store: PropTypes.object,
    intl: PropTypes.object
};

AdmissionLocationList.propTypes = {
    activeUuid: PropTypes.string,
    admissionLocationFunctions: PropTypes.object.isRequired
};
