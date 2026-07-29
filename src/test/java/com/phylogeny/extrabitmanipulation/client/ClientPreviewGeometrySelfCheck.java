package com.phylogeny.extrabitmanipulation.client;

import java.util.List;

/** Tiny executable check for the GL-free prism geometry used by sculpt previews. */
public final class ClientPreviewGeometrySelfCheck
{
	private ClientPreviewGeometrySelfCheck() {}

	public static void main(String[] args)
	{
		Prism prism = new Prism(false, true);
		List<Prism.Segment> closed = prism.segments(1.0F, false);
		List<Prism.Segment> open = prism.segments(1.0F, true);
		require(!closed.isEmpty(), "closed triangular prism must emit wire geometry");
		require(open.size() < closed.size(), "open prism must omit its end geometry");
		for (Prism.Segment segment : closed)
		{
			require(segment.from().isFinite() && segment.to().isFinite(),
					"preview vertices must stay finite");
			require(!segment.from().equals(segment.to()), "preview segments must have non-zero length");
		}
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
