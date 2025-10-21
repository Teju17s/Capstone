// import axios from 'axios'
// const API = axios.create({ baseURL: 'http://localhost:8080' })
// export function bookFd(payload){ return API.post('/fd/book', payload) }
// export function getFds(userId){ return API.get(`/fd/user/${userId}`) }




import axios from 'axios'
//const API = axios.create({ baseURL: 'http://localhost:8080' })
const API = axios.create({ baseURL: 'http://localhost:8084' })

export function bookFd(payload){ return API.post('/fd/book', payload) }
export function getFds(userId){ return API.get(`/fd/user/${userId}`) }
