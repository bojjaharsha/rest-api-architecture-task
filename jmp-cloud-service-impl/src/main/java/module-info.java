open module jmp.cloud.service.impl {
    requires transitive jmp.service.api;
    requires spring.context;
    requires spring.tx;
    requires spring.data.commons;
    requires spring.data.jpa;
    exports com.learning.rest.impl;
    exports com.learning.rest.impl.repo;
}