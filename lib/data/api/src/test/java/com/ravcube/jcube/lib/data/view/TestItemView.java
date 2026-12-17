package com.ravcube.jcube.lib.data.view;

import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import com.ravcube.jcube.lib.data.entity.TestItem;

@EntityView(TestItem.class)
public interface TestItemView {

    @IdMapping
    Long getId();

    String getName();
}
