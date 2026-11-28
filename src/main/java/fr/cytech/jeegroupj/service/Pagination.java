package fr.cytech.jeegroupj.service;

import java.util.List;

public class Pagination<E> {
    private final int limit;
    private final List<E> list;

    public Pagination(List<E> list, int limit) {
        this.limit = limit;
        this.list = list;
    }

    public int getMaxPage() {
        int nbElem = list.size();
        return nbElem == 0 ? 1 : (1 + (nbElem - 1) / limit);
    }

    public int parsePage(String pageStr) {
        if (pageStr == null) {
            return 1;
        }
        int page;
        try {
            page = Integer.parseInt(pageStr);
        } catch (NumberFormatException e) {
            return 1;
        }
        return Integer.max(1, Integer.min(getMaxPage(), page));
    }

    public List<E> paginate(int page) {
        return list.subList(limit * (page - 1), Integer.min(limit * page, list.size()));
    }
}
