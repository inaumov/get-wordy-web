const explanationsAPI = import.meta.env.VITE_BACKEND_API + "/explanations";

export function fetchExplanation(wordId) {
    return fetch(`${explanationsAPI}/${wordId}`)
        .catch(err => {
            console.error("HTTP error: ", err);
            throw err;
        });
}

export function addExplanation(wordData) {
    return fetch(explanationsAPI, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(wordData),
    }).catch(err => {
        console.error("HTTP error: ", err);
        throw err;
    });
}

export function editExplanation(wordId, wordData) {
    return fetch(`${explanationsAPI}/${wordId}`, {
        method: 'PUT',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(wordData),
    }).catch(err => {
        console.error("HTTP error: ", err);
        throw err;
    });
}

export function deleteExplanation(wordId) {
    return fetch(`${explanationsAPI}/${wordId}`, {method: 'DELETE'})
        .catch(err => {
            console.error("HTTP error: ", err);
            throw err;
        });
}
