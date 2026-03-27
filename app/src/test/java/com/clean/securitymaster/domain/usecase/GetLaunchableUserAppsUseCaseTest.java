package com.clean.securitymaster.domain.usecase;

import android.content.Context;

import com.clean.securitymaster.bean.TaskInfo;
import com.clean.securitymaster.data.apps.AppListDataSource;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class GetLaunchableUserAppsUseCaseTest {

    @Test
    public void returnsDataFromDataSource() {
        List<TaskInfo> expected = new ArrayList<>();
        expected.add(new TaskInfo());
        expected.add(new TaskInfo());

        AppListDataSource fakeDataSource = new AppListDataSource() {
            @Override
            public List<TaskInfo> getLaunchableUserApps(Context context) {
                return expected;
            }
        };

        GetLaunchableUserAppsUseCase useCase = new GetLaunchableUserAppsUseCase(fakeDataSource);
        List<TaskInfo> result = useCase.execute(null);

        Assert.assertEquals(2, result.size());
        Assert.assertSame(expected, result);
    }
}
