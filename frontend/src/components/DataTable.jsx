import { useEffect, useState } from 'react';
import Box from '@mui/material/Box';
import CircularProgress from '@mui/material/CircularProgress';
import Table from '@mui/material/Table';
import TableBody from '@mui/material/TableBody';
import TableCell from '@mui/material/TableCell';
import TableContainer from '@mui/material/TableContainer';
import TableHead from '@mui/material/TableHead';
import TablePagination from '@mui/material/TablePagination';
import TableRow from '@mui/material/TableRow';
import Typography from '@mui/material/Typography';

function readValue(row, column) {
  if (typeof column.accessor === 'function') {
    return column.accessor(row);
  }
  return row?.[column.id];
}

export default function DataTable({
  columns = [],
  rows = [],
  keyId = 'id',
  loading = false,
  emptyMessage = 'No records found.',
  actions,
  onRowClick,
  page,
  total,
  rowsPerPage = 10,
  onPageChange,
  onRowsPerPageChange
}) {
  const [localPage, setLocalPage] = useState(0);
  const currentPage = page ?? localPage;
  const count = total ?? rows.length;

  useEffect(() => {
    if (page === undefined && currentPage > 0 && currentPage * rowsPerPage >= count) {
      setLocalPage(0);
    }
  }, [count, currentPage, page, rowsPerPage]);

  const handlePageChange = (event, nextPage) => {
    if (onPageChange) {
      onPageChange(event, nextPage);
    } else {
      setLocalPage(nextPage);
    }
  };

  const handleRowsPerPageChange = (event) => {
    const nextRowsPerPage = Number(event.target.value);
    if (onRowsPerPageChange) {
      onRowsPerPageChange(event, nextRowsPerPage);
    } else {
      setLocalPage(0);
    }
  };

  return (
    <>
      <TableContainer>
        <Table size="small">
          <TableHead>
            <TableRow>
              {columns.map((column) => (
                <TableCell key={column.id} align={column.align || 'left'} sx={{ fontWeight: 700 }}>
                  {column.label}
                </TableCell>
              ))}
              {actions && <TableCell align="right" sx={{ fontWeight: 700 }}>Actions</TableCell>}
            </TableRow>
          </TableHead>
          <TableBody>
            {loading ? (
              <TableRow>
                <TableCell colSpan={columns.length + (actions ? 1 : 0)} align="center" sx={{ py: 5 }}>
                  <Box sx={{ display: 'flex', justifyContent: 'center' }}>
                    <CircularProgress size={28} />
                  </Box>
                </TableCell>
              </TableRow>
            ) : rows.length === 0 ? (
              <TableRow>
                <TableCell colSpan={columns.length + (actions ? 1 : 0)} align="center" sx={{ py: 5 }}>
                  <Typography variant="body2" color="text.secondary">
                    {emptyMessage}
                  </Typography>
                </TableCell>
              </TableRow>
            ) : (
              rows.map((row, index) => (
                <TableRow
                  key={row?.[keyId] ?? row?.id ?? index}
                  hover={Boolean(onRowClick)}
                  onClick={onRowClick ? () => onRowClick(row) : undefined}
                  sx={{ cursor: onRowClick ? 'pointer' : 'default' }}
                >
                  {columns.map((column) => (
                    <TableCell key={column.id} align={column.align || 'left'}>
                      {column.render
                        ? column.render(row)
                        : (readValue(row, column) ?? '-')}
                    </TableCell>
                  ))}
                  {actions && (
                    <TableCell align="right" onClick={(event) => event.stopPropagation()}>
                      {actions(row)}
                    </TableCell>
                  )}
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </TableContainer>

      {!loading && count > 0 && (
        <TablePagination
          component="div"
          count={count}
          page={Math.min(currentPage, Math.max(0, Math.ceil(count / rowsPerPage) - 1))}
          rowsPerPage={rowsPerPage}
          onPageChange={handlePageChange}
          onRowsPerPageChange={handleRowsPerPageChange}
          rowsPerPageOptions={[5, 10, 25]}
        />
      )}
    </>
  );
}
