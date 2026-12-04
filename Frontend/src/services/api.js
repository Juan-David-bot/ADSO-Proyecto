import axios from 'axios'

const api = axios.create({

    baseURL:
        import.meta.env.VITE_API_URL ||
        'http://localhost:8080/api',

    withCredentials: true,

    withXSRFToken: true,

    xsrfCookieName: 'XSRF-TOKEN',

    xsrfHeaderName: 'X-XSRF-TOKEN',

    timeout: 15000,

    headers: {

        Accept: 'application/json'

    }

})

export default api