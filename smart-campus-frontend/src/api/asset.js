import request from '@/utils/request'

export function listAssets() {
    return request({
        url: '/campus/asset/list',
        method: 'get'
    })
}

export function addAsset(data) {
    return request({
        url: '/campus/asset/add',
        method: 'post',
        data
    })
}

export function updateAsset(data) {
    return request({
        url: '/campus/asset/update',
        method: 'post',
        data
    })
}

export function deleteAsset(id) {
    return request({
        url: `/campus/asset/delete/${id}`,
        method: 'post'
    })
}
