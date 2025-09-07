// frontend/src/components/PaginationComponent.js
import React from 'react';
import { Pagination, PaginationItem, PaginationLink } from 'reactstrap';

const PaginationComponent = ({ currentPage, totalPages, handlePageChange }) => (
    <Pagination>
        <PaginationItem disabled={currentPage <= 0}>
            <PaginationLink onClick={() => handlePageChange(currentPage - 1)} previous />
        </PaginationItem>
        {[...Array(totalPages)].map((_, index) => (
            <PaginationItem active={index === currentPage} key={index}>
                <PaginationLink onClick={() => handlePageChange(index)}>
                    {index + 1}
                </PaginationLink>
            </PaginationItem>
        ))}
        <PaginationItem disabled={currentPage >= totalPages - 1}>
            <PaginationLink onClick={() => handlePageChange(currentPage + 1)} next />
        </PaginationItem>
    </Pagination>
);

export default PaginationComponent;
