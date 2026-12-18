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

import BedBlock from 'components/admissionLocation/rightPanel/bedLayout/bedBlock';

export default class BedLayoutRow extends React.Component {
    constructor(props, context) {
        super(props, context);

        this.intl = context.intl;
        this.initData = this.initData.bind(this);
        this.initData(props);
    }

    componentWillUpdate(nextProps, nextState) {
        this.initData(nextProps);
    }

    initData(props) {
        this.rowBeds = [];
        for (let col = 1; col <= props.layoutColumn; col++) {
            if (typeof props.rowBeds[col] == 'undefined') {
                this.rowBeds[col] = {
                    bedId: null,
                    bedNumber: null,
                    bedType: null,
                    bedUuid: null,
                    columnNumber: col,
                    rowNumber: props.row,
                    status: null
                };
            } else {
                this.rowBeds[col] = props.rowBeds[col];
            }
        }
    }

    render() {
        return (
            <div className="bed-layout-row">
                {' '}
                {this.rowBeds.map((bed, key) => (
                    <BedBlock
                        key={key}
                        bed={bed}
                        layoutRow={this.props.layoutColumn}
                        layoutColumn={this.props.layoutColumn}
                        admissionLocationFunctions={this.props.admissionLocationFunctions}
                        loadAdmissionLocationLayout={this.props.loadAdmissionLocationLayout}
                    />
                ))}
            </div>
        );
    }
}

BedLayoutRow.propTypes = {
    layoutRow: PropTypes.number.isRequired,
    layoutColumn: PropTypes.number.isRequired,
    row: PropTypes.number.isRequired,
    rowBeds: PropTypes.array.isRequired,
    loadAdmissionLocationLayout: PropTypes.func.isRequired,
    admissionLocationFunctions: PropTypes.object.isRequired
};

BedLayoutRow.contextTypes = {
    intl: PropTypes.object
};
