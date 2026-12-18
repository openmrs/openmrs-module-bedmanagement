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
import {mount, shallow} from 'enzyme';
import {shallowToJson} from 'enzyme-to-json';
import {IntlProvider} from 'react-intl';

import AdmissionLocationList from 'components/admissionLocation/rightPanel/admissionLocationList';
import admissionLocationFunctionsMock from 'components/__mocks__/admissionLocationFunctions-mock';
import messages from 'i18n/messages';

const intlProvider = new IntlProvider({locale: 'en', messages: messages['en']}, {});
const {intl} = intlProvider.getChildContext();
const testData = {
    props: {
        admissionLocationFunctions: admissionLocationFunctionsMock,
        admissionLocations: admissionLocationFunctionsMock.getAdmissionLocations()
    },
    context: {
        intl: intl
    }
};

describe('AdmissionLocationList', () => {
    it('Should render location list properly for child location', () => {
        const generalWardLocationList = shallow(
            <AdmissionLocationList
                activeUuid="baf7bd38-d225-11e4-9c67-080027b662ec"
                admissionLocationFunctions={testData.props.admissionLocationFunctions}
            />,
            {context: testData.context}
        );

        expect(generalWardLocationList.find('LocationBlock').length).toBe(2);
        expect(shallowToJson(generalWardLocationList)).toMatchSnapshot();
    });

    it('Should render location list properly for root location', () => {
        const labourWardLocationList = shallow(
            <AdmissionLocationList
                activeUuid="bb0e512e-d225-11e4-9c67-080027b662ec"
                admissionLocationFunctions={testData.props.admissionLocationFunctions}
            />,
            {context: testData.context}
        );

        expect(labourWardLocationList.find('LocationBlock').length).toBe(0);
        expect(shallowToJson(labourWardLocationList)).toMatchSnapshot();
    });

    it('Should render location list properly with no selection', () => {
        const noSelectionLocationList = shallow(
                <AdmissionLocationList
                        activeUuid={null}
                        admissionLocationFunctions={testData.props.admissionLocationFunctions}
                />,
                {context: testData.context}
        );

        expect(noSelectionLocationList.find('LocationBlock').length).toBe(2);
        expect(shallowToJson(noSelectionLocationList)).toMatchSnapshot();
    });

    it('Should trigger event handler', () => {
        const spyOnAddWardClickHandler = jest.spyOn(AdmissionLocationList.prototype, 'addWardClickHandler');
        const spyOnSetState = jest.spyOn(testData.props.admissionLocationFunctions, 'setState');
        const generalWardLocationList = mount(
            <AdmissionLocationList
                activeUuid="baf7bd38-d225-11e4-9c67-080027b662ec"
                admissionLocationFunctions={testData.props.admissionLocationFunctions}
            />,
            {context: testData.context}
        );

        generalWardLocationList.find('.fa-plus').simulate('click');
        expect(spyOnAddWardClickHandler).toHaveBeenCalled();
        expect(spyOnSetState).toHaveBeenCalledWith({
            activePage: 'addEditLocation',
            pageData: {
                operation: 'add'
            },
            activeUuid: 'baf7bd38-d225-11e4-9c67-080027b662ec'
        });
    });
});
