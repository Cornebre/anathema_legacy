package net.sf.anathema.character.mutations.model;

import net.sf.anathema.character.generic.rules.IExaltedSourceBook;

import java.util.ArrayList;
import java.util.List;

public class Mutations {

  private final List<IMutation> mutations = new ArrayList<>();

  public void add(String id, MutationType type) {
    mutations.add(new Mutation(id, type));
  }

  public Mutation add(String id, MutationType type, IExaltedSourceBook book, int page) {
    Mutation mutation = new Mutation(id, type, book, page);
    mutations.add(mutation);
    return mutation;
  }

  public List<IMutation> asList() {
    return mutations;
  }
}