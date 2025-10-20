import React, {useState, useEffect} from "react"
import axios from "axios"

function ApiTest () {
    const [testCall, setTestCall] = useState([]);
    useEffect(() => {
        axios.get("http://localhost:8080/api/hello")
        .then(response => {
            setTestCall(response.data);
        })
        .catch(error => {
            console.error(error);
        })
    }, []);

    return (
        <h1>{testCall}</h1>
    )
}
export default ApiTest