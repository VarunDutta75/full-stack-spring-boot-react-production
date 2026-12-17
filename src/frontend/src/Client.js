import fetch from 'unfetch';

const checkStatus = response => {
    if (response.ok) {
        return response;
    }
    // convert non-2xx HTTP responses into errors:
    const error = new Error(response.statusText);
    error.response = response;
    return Promise.reject(error);
}

export const getAllStudents = () =>
    fetch("api/v1/students", {
        credentials: "same-origin"
    })
        .then(checkStatus);

export const addNewStudent = student =>

    getCsrfToken().then(csrfToken =>
        fetch("api/v1/students", {
                credentials: "same-origin",
                headers: {

                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': csrfToken
                },
                method: 'POST',
                body: JSON.stringify(student)
            }
        )
    ).then(checkStatus);

export const updateStudent = student =>
    getCsrfToken().then(csrfToken =>
        fetch("api/v1/students", {
                credentials: "same-origin",
                headers: {
                    'Content-Type': 'application/json',
                    'X-XSRF-TOKEN': csrfToken
                },
                method: 'PUT',
                body: JSON.stringify(student)
            }
        )
    ).then(checkStatus);

export const deleteStudent = studentId =>
    getCsrfToken().then(csrfToken =>
        fetch(`api/v1/students/${studentId}`, {
            credentials: "same-origin",
            headers: {
                'X-XSRF-TOKEN': csrfToken
            },
            method: 'DELETE'
        })
    ).then(checkStatus);

const getCsrfToken = async () => {
    const response = await fetch("/login", {
        credentials: "same-origin"
    });
    await checkStatus(response);

    const csrfCookie = document.cookie
        .split("; ")
        .find(cookie => cookie.startsWith("XSRF-TOKEN="));

    if (!csrfCookie) {
        throw new Error("CSRF token cookie was not set");
    }

    return decodeURIComponent(csrfCookie.substring("XSRF-TOKEN=".length));
};

export const loginUser = async (username, password) => {
    const csrfToken = await getCsrfToken();
    const response = await fetch("/api/v1/auth/login", {
        credentials: "same-origin",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded",
            "X-Requested-With": "XMLHttpRequest",
            "X-XSRF-TOKEN": csrfToken
        },
        method: "POST",
        body: new URLSearchParams({ username, password }).toString()
    });

    if (response.status === 204) {
        return response;
    }
    if (response.status === 401) {
        const error = new Error("Invalid username or password");
        error.response = response;
        throw error;
    }

    return checkStatus(response);
};

export const logoutUser = async () => {
    const csrfToken = await getCsrfToken();
    const response = await fetch("/api/v1/auth/logout", {
        credentials: "same-origin",
        headers: {
            "X-XSRF-TOKEN": csrfToken
        },
        method: "POST"
    });

    if (response.status === 204) {
        return response;
    }

    return checkStatus(response);
};