package com.aakash.Xiaomihyperisland;

import com.aakash.Xiaomihyperisland.IPrivilegedLogCallback;

interface IPrivilegedService {
    void setLogCallback(IPrivilegedLogCallback callback);
    boolean setPackageNetworkingEnabled(int uid, boolean enabled);
}
