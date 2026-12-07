package org.openmrs.module.bedmanagement.aop;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Date;

import org.junit.Test;
import org.openmrs.Visit;
import org.openmrs.api.VisitService;
import org.springframework.aop.MethodMatcher;

public class VisitSaveBedReleaseAdvisorUnitTest {
	
	private final MethodMatcher methodMatcher = new VisitSaveBedReleaseAdvisor().getPointcut().getMethodMatcher();
	
	@Test
	public void shouldMatchSaveVisit() throws Exception {
		assertThat(methodMatcher.matches(VisitService.class.getMethod("saveVisit", Visit.class), VisitService.class),
		    is(true));
	}
	
	@Test
	public void shouldNotMatchEndVisit() throws Exception {
		assertThat(
		    methodMatcher.matches(VisitService.class.getMethod("endVisit", Visit.class, Date.class), VisitService.class),
		    is(false));
	}
	
	@Test
	public void shouldNotMatchGetVisit() throws Exception {
		assertThat(methodMatcher.matches(VisitService.class.getMethod("getVisit", Integer.class), VisitService.class),
		    is(false));
	}
}
