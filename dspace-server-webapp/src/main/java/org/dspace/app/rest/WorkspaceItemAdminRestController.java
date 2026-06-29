/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest;

import static org.dspace.app.rest.utils.RegexUtils.REGEX_REQUESTMAPPING_IDENTIFIER_AS_DIGIT;

import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import org.dspace.app.rest.utils.ContextUtil;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.WorkspaceItem;
import org.dspace.content.service.InstallItemService;
import org.dspace.content.service.WorkspaceItemService;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ControllerUtils;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrative workspace actions for workspace items.
 */
@RestController
@RequestMapping("/api/admin/workspaceitems" + REGEX_REQUESTMAPPING_IDENTIFIER_AS_DIGIT)
public class WorkspaceItemAdminRestController {

    @Autowired
    private WorkspaceItemService workspaceItemService;

    @Autowired
    private InstallItemService installItemService;

    /**
     * Publish a workspace item directly as an administrator.
     *
     * @param id workspace item id
     * @param request current request
     * @return empty response on success
     * @throws SQLException if database access fails
     * @throws AuthorizeException if authorization fails
     */
    @PostMapping("/publish")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<RepresentationModel<?>> publish(@PathVariable Integer id, HttpServletRequest request)
        throws SQLException, AuthorizeException {
        Context context = ContextUtil.obtainContext(request);

        WorkspaceItem workspaceItem = workspaceItemService.find(context, id);
        if (workspaceItem == null) {
            throw new ResourceNotFoundException("No such workspace item: " + id);
        }

        installItemService.installItem(context, workspaceItem);
        context.complete();

        return ControllerUtils.toEmptyResponse(HttpStatus.NO_CONTENT);
    }
}
