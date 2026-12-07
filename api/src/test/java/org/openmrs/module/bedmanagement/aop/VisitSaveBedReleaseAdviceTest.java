package org.openmrs.module.bedmanagement.aop;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.fail;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.openmrs.Person;
import org.openmrs.PersonName;
import org.openmrs.User;
import org.openmrs.api.APIAuthenticationException;
import org.openmrs.api.ValidationException;
import org.openmrs.api.context.UsernamePasswordCredentials;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openmrs.Patient;
import org.openmrs.Visit;
import org.openmrs.api.PatientService;
import org.openmrs.api.VisitService;
import org.openmrs.api.context.Context;
import org.openmrs.module.bedmanagement.BedDetails;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.openmrs.test.BaseModuleContextSensitiveTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Tests {@link VisitSaveBedReleaseAdvice} through {@link VisitService}. Tests do not load the
 * module's {@code config.xml}, so the advice is added to the service here the way the module loader
 * adds it.
 */
public class VisitSaveBedReleaseAdviceTest extends BaseModuleContextSensitiveTest {
	
	@Autowired
	private BedManagementService bedManagementService;
	
	private final VisitSaveBedReleaseAdvice advice = new VisitSaveBedReleaseAdvice();
	
	/**
	 * Whether {@link #beforeAllTests()} opened a session, as it does for a test that runs without a
	 * transaction.
	 */
	private boolean openedSession;
	
	@Before
	public void beforeAllTests() throws Exception {
		if (!TransactionSynchronizationManager.hasResource(applicationContext.getBean("sessionFactory"))) {
			Context.openSession();
			openedSession = true;
		}
		executeDataSet("testPatientsDataset.xml");
		executeDataSet("bedManagementDAOComponentTestDataset.xml");
		Context.addAdvice(VisitService.class, advice);
	}
	
	@After
	public void removeAdvice() {
		Context.removeAdvice(VisitService.class, advice);
		if (openedSession) {
			Context.closeSession();
		}
	}
	
	@Test
	public void testBedAssignmentEndsWhenisitEnds() {
		VisitService visitService = Context.getVisitService();
		PatientService patientService = Context.getPatientService();
		Patient patient = patientService.getPatient(1001);
		Visit visit = visitService.getVisit(1001);
		
		Date now = new Date();
		visit.setStopDatetime(now);
		visitService.endVisit(visit, now);
		
		BedDetails updatedBedDetails = bedManagementService.getBedAssignmentDetailsByPatient(patient);
		assertThat("Bed failed to unassign when corresponding visit ends", updatedBedDetails, is(nullValue()));
	}
	
	@Test
	public void savingAVisitWithAStopTimeShouldReleaseTheBed() {
		VisitService visitService = Context.getVisitService();
		Patient patient = Context.getPatientService().getPatient(1001);
		
		Visit visit = visitService.getVisit(1001);
		visit.setStopDatetime(new Date());
		visitService.saveVisit(visit);
		
		assertThat(bedManagementService.getBedAssignmentDetailsByPatient(patient), is(nullValue()));
	}
	
	@Test
	public void savingAVisitThatHasNotEndedShouldKeepTheBed() {
		VisitService visitService = Context.getVisitService();
		Patient patient = Context.getPatientService().getPatient(1001);
		
		Visit visit = visitService.getVisit(1001);
		visit.setVisitType(visitService.getVisitType(2));
		visitService.saveVisit(visit);
		
		assertThat(bedManagementService.getBedAssignmentDetailsByPatient(patient), is(notNullValue()));
	}
	
	@Test
	public void creatingAVisitWithAStopTimeShouldKeepThePatientsBed() {
		VisitService visitService = Context.getVisitService();
		Patient patient = Context.getPatientService().getPatient(1001);
		Visit existingVisit = visitService.getVisit(1001);
		
		Calendar start = Calendar.getInstance();
		start.setTime(existingVisit.getStartDatetime());
		start.add(Calendar.YEAR, -1);
		Calendar stop = (Calendar) start.clone();
		stop.add(Calendar.DAY_OF_MONTH, 1);
		Visit visit = new Visit(patient, existingVisit.getVisitType(), start.getTime());
		visit.setStopDatetime(stop.getTime());
		visit.setLocation(existingVisit.getLocation());
		visitService.saveVisit(visit);
		
		assertThat(visit.getVisitId(), is(notNullValue()));
		assertThat(bedManagementService.getBedAssignmentDetailsByPatient(patient), is(notNullValue()));
	}
	
	@Test
	public void savingAnEndedVisitAgainShouldNotChangeItsBedAssignment() {
		VisitService visitService = Context.getVisitService();
		Visit visit = visitService.getVisit(1001);
		visit.setStopDatetime(new Date());
		visitService.saveVisit(visit);
		Context.flushSession();
		Context.clearSession();
		Date endDatetime = endedAssignment(visit.getUuid()).getEndDatetime();
		
		visit = visitService.getVisit(1001);
		visit.setVisitType(visitService.getVisitType(2));
		visitService.saveVisit(visit);
		Context.flushSession();
		Context.clearSession();
		
		assertThat(endedAssignment(visit.getUuid()).getEndDatetime(), is(endDatetime));
	}
	
	private BedPatientAssignment endedAssignment(String visitUuid) {
		assertThat(bedManagementService.getBedPatientAssignmentByVisit(visitUuid, false).isEmpty(), is(true));
		List<BedPatientAssignment> assignments = bedManagementService.getBedPatientAssignmentByVisit(visitUuid, true);
		assertThat(assignments.size(), is(1));
		return assignments.get(0);
	}
	
	@Test
	public void rejectedVisitEditShouldNotBeStoredOrReleaseTheBed() {
		VisitService visitService = Context.getVisitService();
		Patient patient = Context.getPatientService().getPatient(1001);
		
		Visit visit = visitService.getVisit(1001);
		Calendar beforeStart = Calendar.getInstance();
		beforeStart.setTime(visit.getStartDatetime());
		beforeStart.add(Calendar.DAY_OF_MONTH, -1);
		visit.setStopDatetime(beforeStart.getTime());
		try {
			visitService.saveVisit(visit);
			fail("Expected the visit to be rejected for ending before it starts");
		}
		catch (ValidationException expected) {}
		Context.clearSession();
		
		assertThat("Rejected visit edit was stored", visitService.getVisit(1001).getStopDatetime(), is(nullValue()));
		
		assertThat("Bed released for a visit edit that was rejected",
		    bedManagementService.getBedAssignmentDetailsByPatient(patient), is(notNullValue()));
	}
	
	/**
	 * With no transaction around the call, an edit that validation rejects must leave both the visit
	 * and its bed as they were. This test commits, so it deletes all data when it is done.
	 */
	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public void rejectedVisitEditOutsideATransactionShouldNotBeStoredOrReleaseTheBed() throws Exception {
		// a user left signed in by an earlier test is not rolled back with it here
		Context.logout();
		authenticate();
		VisitService visitService = Context.getVisitService();
		try {
			Patient patient = Context.getPatientService().getPatient(1001);
			
			Visit visit = visitService.getVisit(1001);
			Calendar beforeStart = Calendar.getInstance();
			beforeStart.setTime(visit.getStartDatetime());
			beforeStart.add(Calendar.DAY_OF_MONTH, -1);
			visit.setStopDatetime(beforeStart.getTime());
			try {
				visitService.saveVisit(visit);
				fail("Expected the visit to be rejected for ending before it starts");
			}
			catch (ValidationException expected) {}
			Context.clearSession();
			
			assertThat("Rejected visit edit was stored", visitService.getVisit(1001).getStopDatetime(), is(nullValue()));
			assertThat("Bed released for a visit edit that was rejected",
			    bedManagementService.getBedAssignmentDetailsByPatient(patient), is(notNullValue()));
		}
		finally {
			deleteAllData();
		}
	}
	
	/**
	 * Signs in as a user with no role, holding only what ending a visit needs outside bed management,
	 * plus the bed READ privileges: no "Assign Beds" and no "Edit Admission Locations".
	 */
	private void becomeUserWithoutBedWritePrivileges() {
		Person person = new Person();
		person.setGender("F");
		person.addName(new PersonName("Records", null, "Officer"));
		User user = new User(person);
		user.setUsername("records-officer");
		Context.getUserService().createUser(user, "Records0fficer");
		Context.logout();
		Context.authenticate(new UsernamePasswordCredentials("records-officer", "Records0fficer"));
		for (String privilege : new String[] { "Edit Visits", "Get Visits", "Get Visit Types", "Get Visit Attribute Types",
		        "Get Patients", "Get Encounters", "Get Locations", "Get Concepts", "Get Global Properties", "Get Beds",
		        "Get Admission Locations" }) {
			Context.addProxyPrivilege(privilege);
		}
	}
	
	@Test
	public void endingAVisitWithNoBedAssignmentShouldNotRequireBedWritePrivileges() {
		VisitService visitService = Context.getVisitService();
		Patient patient = Context.getPatientService().getPatient(1001);
		// as admin, take the patient out of the bed the dataset gives this visit, so it
		// has none left
		bedManagementService.unAssignPatientFromBed(patient);
		Context.flushSession();
		
		becomeUserWithoutBedWritePrivileges();
		visitService.endVisit(visitService.getVisit(1001), new Date());
		
		assertThat(visitService.getVisit(1001).getStopDatetime(), is(notNullValue()));
	}
	
	@Test(expected = APIAuthenticationException.class)
	public void endingAVisitWithABedAssignmentShouldStillRequireBedWritePrivileges() {
		VisitService visitService = Context.getVisitService();
		
		becomeUserWithoutBedWritePrivileges();
		visitService.endVisit(visitService.getVisit(1001), new Date());
	}
	
	/**
	 * Control for the test above: the same user ends the same visit once given the two bed write
	 * privileges, so those, and nothing else, are what it was refused for.
	 */
	@Test
	public void endingAVisitWithABedAssignmentShouldFreeTheBedForAUserWithBedWritePrivileges() {
		VisitService visitService = Context.getVisitService();
		Patient patient = Context.getPatientService().getPatient(1001);
		
		becomeUserWithoutBedWritePrivileges();
		Context.addProxyPrivilege("Assign Beds");
		Context.addProxyPrivilege("Edit Admission Locations");
		visitService.endVisit(visitService.getVisit(1001), new Date());
		
		assertThat(bedManagementService.getBedAssignmentDetailsByPatient(patient), is(nullValue()));
	}
	
	/**
	 * With no transaction around the call, a user who may end visits but not release beds ends a visit
	 * that has a bed. The refusal must leave both the visit and its bed as they were. This test
	 * commits, so it deletes all data when it is done.
	 */
	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	public void refusedBedReleaseOutsideATransactionShouldNotStoreTheVisitEnd() throws Exception {
		// a user left signed in by an earlier test is not rolled back with it here
		Context.logout();
		authenticate();
		VisitService visitService = Context.getVisitService();
		try {
			Patient patient = Context.getPatientService().getPatient(1001);
			
			becomeUserWithoutBedWritePrivileges();
			Visit visit = visitService.getVisit(1001);
			visit.setStopDatetime(new Date());
			try {
				visitService.saveVisit(visit);
				fail("Expected the bed release to be refused");
			}
			catch (APIAuthenticationException expected) {}
			Context.logout();
			authenticate();
			Context.clearSession();
			
			assertThat("Visit end was stored although the bed release was refused",
			    visitService.getVisit(1001).getStopDatetime(), is(nullValue()));
			assertThat("Bed was released although the release was refused",
			    bedManagementService.getBedAssignmentDetailsByPatient(patient), is(notNullValue()));
		}
		finally {
			Context.logout();
			authenticate();
			deleteAllData();
		}
	}
}
