package org.openmrs.module.bedmanagement.aop;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Date;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.openmrs.Visit;
import org.openmrs.api.VisitService;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.openmrs.module.bedmanagement.service.BedManagementService;

/**
 * Unit tests for {@link VisitSaveBedReleaseAdvice}.
 * <p>
 * {@code unAssignBedsInEndedVisit} requires "Assign Beds" and "Edit Admission Locations". The
 * advice runs on every save of an ended visit, so it must only call it when the visit actually has
 * an active bed assignment to end; otherwise ending a visit of a patient who never had a bed would
 * demand bed write privileges from every user who can end a visit.
 */
@RunWith(MockitoJUnitRunner.class)
public class VisitSaveBedReleaseAdviceUnitTest {
	
	@Mock
	private BedManagementService bedManagementService;
	
	private VisitSaveBedReleaseAdvice advice;
	
	@Before
	public void setUp() {
		advice = new VisitSaveBedReleaseAdvice(bedManagementService);
	}
	
	private Visit visit(Date stopDatetime) {
		Visit visit = new Visit();
		visit.setVisitId(1001);
		visit.setUuid("visit-uuid");
		visit.setStopDatetime(stopDatetime);
		return visit;
	}
	
	private static Method visitServiceMethod(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
		return VisitService.class.getMethod(name, parameterTypes);
	}
	
	private void afterSaveVisit(Visit visit) throws Exception {
		advice.afterReturning(visit, visitServiceMethod("saveVisit", Visit.class), new Object[] { visit }, null);
	}
	
	@Test
	public void afterReturningShouldNotUnassignBedsWhenTheEndedVisitHasNoActiveBedAssignment() throws Exception {
		Visit visit = visit(new Date());
		when(bedManagementService.getBedPatientAssignmentByVisit("visit-uuid", false))
		        .thenReturn(Collections.<BedPatientAssignment> emptyList());
		
		afterSaveVisit(visit);
		
		verify(bedManagementService, never()).unAssignBedsInEndedVisit(any(Visit.class));
	}
	
	@Test
	public void afterReturningShouldUnassignBedsWhenTheEndedVisitHasAnActiveBedAssignment() throws Exception {
		Visit visit = visit(new Date());
		when(bedManagementService.getBedPatientAssignmentByVisit("visit-uuid", false))
		        .thenReturn(Collections.singletonList(new BedPatientAssignment()));
		
		afterSaveVisit(visit);
		
		verify(bedManagementService).unAssignBedsInEndedVisit(visit);
	}
	
	@Test
	public void afterReturningShouldDoNothingForAVisitThatHasNotEnded() throws Exception {
		afterSaveVisit(visit(null));
		
		verifyNoInteractions(bedManagementService);
	}
	
	@Test
	public void afterReturningShouldDoNothingForAVisitWithoutAnId() throws Exception {
		Visit visit = new Visit();
		visit.setStopDatetime(new Date());
		
		afterSaveVisit(visit);
		
		verifyNoInteractions(bedManagementService);
	}
	
	@Test
	public void afterReturningShouldDoNothingForEndVisit() throws Exception {
		Visit visit = visit(new Date());
		
		advice.afterReturning(visit, visitServiceMethod("endVisit", Visit.class, Date.class),
		    new Object[] { visit, visit.getStopDatetime() }, null);
		
		verifyNoInteractions(bedManagementService);
	}
	
	@Test
	public void afterReturningShouldDoNothingForGetVisit() throws Exception {
		Visit visit = visit(new Date());
		
		advice.afterReturning(visit, visitServiceMethod("getVisit", Integer.class), new Object[] { 1001 }, null);
		
		verifyNoInteractions(bedManagementService);
	}
}
