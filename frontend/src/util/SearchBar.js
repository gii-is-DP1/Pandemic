
import React, { useState } from 'react';
import axios from 'axios';
import '../static/css/friends/FriendsListing.css';

const SearchBar = ({ userId, token, onResults }) => {
    const [query, setQuery] = useState('');
    const [results, setResults] = useState([]);

    const handleSearch = async (e) => {
        setQuery(e.target.value);
        if (e.target.value.length > 2) {
            const response = await axios.get(`/api/v1/users/search`, {
                params: { name: e.target.value, userId: userId },
                headers: {
                    Authorization: `Bearer ${token}`
                }
            });

            setResults(response.data);
            onResults(response.data);
        } else {
            setResults([]);
            onResults([]);
        }
    };

    return (
        <div className="search-bar-container">
            <input
                type="text"
                value={query}
                onChange={handleSearch}
                placeholder="Search users..."
                className="search-bar-input"
            />
        </div>
    );
};

export default SearchBar;
