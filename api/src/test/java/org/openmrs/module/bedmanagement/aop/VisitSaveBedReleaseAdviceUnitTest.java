package org.openmrs.module.bedmanagement.aop;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Date;

import org.aopalliance.intercept.MethodInvocation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openmrs.Visit;
import org.openmrs.api.APIAuthenticationException;
import org.openmrs.api.VisitService;
import org.openmrs.module.bedmanagement.entity.BedPatientAssignment;
import org.openmrs.module.bedmanagement.service.BedManagementService;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

/**
 * Unit tests for {@link VisitSaveBedReleaseAdvice}.
 */
@ExtendWith(MockitoExtension.class)
public class VisitSaveBedReleaseAdviceUnitTest {
	
	@Mock
	private BedManagementService bedManagementService;
	
	@Mock
	private PlatformTransactionManager transactionManager;
	
	@Mock
	private TransactionStatus transaction;
	
	@Mock
	private MethodInvocation invocation;
	
	private VisitSaveBedReleaseAdvice advice;
	
	@BeforeEach
	public void setUp() {
		advice = new VisitSaveBedReleaseAdvice(bedManagementService, transactionManager);
	}
	
	private Visit visit(Date stopDatetime) {
		Visit visit = new Visit();
		visit.setVisitId(1001);
		visit.setUuid("visit-uuid");
		visit.setStopDatetime(stopDatetime);
		return visit;
	}
	
	private Object saveVisit(Visit visit) throws Throwable {
		when(invocation.getMethod()).thenReturn(VisitService.class.getMethod("saveVisit", Visit.class));
		when(invocation.getArguments()).thenReturn(new Object[] { visit });
		when(invocation.proceed()).thenReturn(visit);
		return advice.invoke(invocation);
	}
	
	@Test
	public void invokeShouldNotUnassignBedsWhenTheEndedVisitHasNoActiveBedAssignment() throws Throwable {
		Visit visit = visit(new Date());
		when(bedManagementService.getBedPatientAssignmentByVisit("visit-uuid", false))
		        .thenReturn(Collections.<BedPatientAssignment> emptyList());
		when(transactionManager.getTransaction(any(TransactionDefinition.class))).thenReturn(transaction);
		
		assertSame(visit, saveVisit(visit));
		
		verify(bedManagementService, never()).unAssignBedsInEndedVisit(any(Visit.class));
		verify(transactionManager).commit(transaction);
	}
	
	@Test
	public void invokeShouldSaveAndUnassignBedsInOneTransactionWhenTheEndedVisitHasAnActiveBedAssignment() throws Throwable {
		Visit visit = visit(new Date());
		when(bedManagementService.getBedPatientAssignmentByVisit("visit-uuid", false))
		        .thenReturn(Collections.singletonList(new BedPatientAssignment()));
		when(transactionManager.getTransaction(any(TransactionDefinition.class))).thenReturn(transaction);
		
		assertSame(visit, saveVisit(visit));
		
		verify(bedManagementService).unAssignBedsInEndedVisit(visit);
		verify(transactionManager).commit(transaction);
		verify(transactionManager, never()).rollback(any(TransactionStatus.class));
	}
	
	@Test
	public void invokeShouldRollBackTheSaveWhenUnassigningTheBedsIsRefused() throws Throwable {
		Visit visit = visit(new Date());
		when(bedManagementService.getBedPatientAssignmentByVisit("visit-uuid", false))
		        .thenReturn(Collections.singletonList(new BedPatientAssignment()));
		when(transactionManager.getTransaction(any(TransactionDefinition.class))).thenReturn(transaction);
		APIAuthenticationException refused = new APIAuthenticationException("refused");
		doThrow(refused).when(bedManagementService).unAssignBedsInEndedVisit(visit);
		
		assertSame(refused, assertThrows(APIAuthenticationException.class, () -> saveVisit(visit)));
		
		verify(transactionManager).rollback(transaction);
		verify(transactionManager, never()).commit(any(TransactionStatus.class));
	}
	
	@Test
	public void invokeShouldDoNothingForAVisitThatHasNotEnded() throws Throwable {
		Visit visit = visit(null);
		
		assertSame(visit, saveVisit(visit));
		
		verifyNoInteractions(bedManagementService, transactionManager);
	}
	
	@Test
	public void invokeShouldDoNothingForEndVisit() throws Throwable {
		Visit visit = visit(null);
		when(invocation.getMethod()).thenReturn(VisitService.class.getMethod("endVisit", Visit.class, Date.class));
		when(invocation.proceed()).thenReturn(visit);
		
		assertSame(visit, advice.invoke(invocation));
		
		verifyNoInteractions(bedManagementService, transactionManager);
	}
	
	@Test
	public void invokeShouldDoNothingForGetVisit() throws Throwable {
		Visit visit = visit(null);
		when(invocation.getMethod()).thenReturn(VisitService.class.getMethod("getVisit", Integer.class));
		when(invocation.proceed()).thenReturn(visit);
		
		assertSame(visit, advice.invoke(invocation));
		
		verifyNoInteractions(bedManagementService, transactionManager);
	}
}
