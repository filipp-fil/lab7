package common.registry;

import common.request.Request;

public interface RequestFactory {
    Request create();
    default Request create(String args) {
        return create();
    }
}