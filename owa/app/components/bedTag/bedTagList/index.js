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

import BedTagListRow from 'components/bedTag/bedTagList/bedTagListRow';

require('./bedTagList.css');
export default class BedTagList extends React.Component {
    constructor(props, context) {
        super(props, context);

        this.intl = context.intl;
        this.addNewHandler = this.addNewHandler.bind(this);
    }

    addNewHandler(event) {
        event.preventDefault();
        this.props.bedTagFunctions.setState({
            activePage: 'addEdit',
            pageData: {
                operation: 'add',
                bedTagId: null
            }
        });
    }

    render() {
        return (
            <fieldset className="bed-Tag-listing">
                <legend>&nbsp; {this.intl.formatMessage({id: 'EXISTING_BED_TAGS'})} &nbsp;</legend>
                <table>
                    <thead>
                        <tr>
                            <th>{this.intl.formatMessage({id: 'NAME'})}</th>
                            <th className="description">{this.intl.formatMessage({id: 'DESCRIPTION'})}</th>
                            <th>{this.intl.formatMessage({id: 'ACTION'})}</th>
                        </tr>
                    </thead>
                    <tbody>
                        {this.props.bedTags.map((bedTag, key) => (
                            <BedTagListRow key={key} bedTag={bedTag} bedTagFunctions={this.props.bedTagFunctions} />
                        ))}
                    </tbody>
                </table>
                <button
                    onClick={this.addNewHandler}
                    value={this.intl.formatMessage({id: 'ADD_NEW'})}
                    className="list-btn">
                    {this.intl.formatMessage({id: 'ADD_NEW'})}
                </button>
            </fieldset>
        );
    }
}

BedTagList.propTags = {
    bedTags: PropTypes.array.isRequired,
    bedTagFunctions: PropTypes.object.isRequired
};

BedTagList.contextTypes = {
    intl: PropTypes.object
};
