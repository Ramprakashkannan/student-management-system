import { useCallback, useEffect, useRef, useState } from 'react';
import { getApiErrorMessage } from '../utils/api';

/**
 * Small helper for API-backed pages.
 * `request` is called immediately with the values in `deps`.
 * `reload(...args)` can be used for manual refreshes and mutations.
 */
export function useRequest(request, deps = [], { immediate = true } = {}) {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(immediate);
  const requestRef = useRef(request);

  requestRef.current = request;

  const run = useCallback(async (...args) => {
    setLoading(true);
    setError('');

    try {
      const result = await requestRef.current(...args);
      setData(result);
      return result;
    } catch (requestError) {
      const message = getApiErrorMessage(requestError);
      setError(message);
      throw requestError;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (!immediate) {
      return undefined;
    }

    let active = true;
    setLoading(true);
    setError('');

    requestRef
      .current()
      .then((result) => {
        if (active) {
          setData(result);
        }
      })
      .catch((requestError) => {
        if (active) {
          setError(getApiErrorMessage(requestError));
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
    // The caller controls refresh through the dependency list.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps);

  return { data, error, loading, reload: run, setData, setError };
}
